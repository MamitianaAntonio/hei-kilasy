package hei.school;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class SubmissionController {

    @Autowired
    private ExerciseRepository exerciseRepository;

    @Autowired
    private StudentRepository studentRepository;

    @Autowired
    private SubmissionRepository submissionRepository;

    @Autowired
    private GradeCalculator gradeCalculator;

    @Autowired
    private JavaMailSender mailSender;

    @PostMapping("/exercises/{id}/submissions")
    public ResponseEntity<?> submit(@PathVariable long id, @RequestBody Map<String, Object> body) {
        if (body.get("studentId") == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "studentId est obligatoire"));
        }
        long studentId = ((Number) body.get("studentId")).longValue();
        String content = (String) body.get("content");
        String repoUrl = (String) body.get("repoUrl");
        if ((content == null || content.isBlank()) && (repoUrl == null || repoUrl.isBlank())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Il faut du code ou un lien vers un dépôt GitHub"));
        }
        if (repoUrl != null && !repoUrl.isBlank() && !repoUrl.startsWith("https://github.com/")) {
            return ResponseEntity.badRequest().body(Map.of("error", "Le lien doit pointer vers GitHub"));
        }

        Optional<Exercise> exerciseOpt = exerciseRepository.findById(id);
        if (exerciseOpt.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Exercice introuvable"));
        }
        if (studentRepository.findById(studentId).isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Étudiant introuvable"));
        }
        if (submissionRepository.existsFor(id, studentId)) {
            return ResponseEntity.status(409).body(Map.of("error", "Cet étudiant a déjà soumis cet exercice"));
        }

        Exercise exercise = exerciseOpt.get();
        LocalDate deadline = exercise.deadline();
        Integer duration = exercise.durationMinutes();
        LocalDateTime now = LocalDateTime.now();
        if (duration != null) {
            Optional<LocalDateTime> startedAtOpt = exerciseRepository.findStart(id, studentId);
            if (startedAtOpt.isEmpty()) {
                return ResponseEntity.status(422).body(Map.of("error",
                        "Cet exercice est minuté : démarrez-le avec POST /exercises/" + id + "/start avant de soumettre"));
            }
            LocalDateTime startedAt = startedAtOpt.get();
            if (now.isAfter(startedAt.plusMinutes(duration))) {
                return ResponseEntity.status(422).body(Map.of("error",
                        "Temps écoulé : l'exercice durait " + duration + " minutes et a été démarré à " + startedAt));
            }
        }
        boolean late = gradeCalculator.isLate(deadline, now);

        long submissionId = submissionRepository.create(id, studentId, content, repoUrl, now);

        Map<String, Object> result = new HashMap<>();
        result.put("id", submissionId);
        result.put("submittedAt", now);
        result.put("late", late);
        result.put("message", late ? "Soumission enregistrée, mais en retard" : "Soumission enregistrée");
        return ResponseEntity.status(201).body(result);
    }

    @GetMapping("/submissions/{id}")
    public ResponseEntity<?> get(@PathVariable long id) {
        Optional<SubmissionDetail> found = submissionRepository.findDetail(id);
        if (found.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Soumission introuvable"));
        }
        SubmissionDetail detail = found.get();
        LocalDateTime submittedAt = detail.submittedAt();

        Map<String, Object> result = new HashMap<>();
        result.put("id", detail.id());
        result.put("exercise", detail.exercise());
        result.put("studentId", detail.studentId());
        result.put("content", detail.content());
        result.put("repoUrl", detail.repoUrl());
        result.put("submittedAt", submittedAt);
        result.put("late", gradeCalculator.isLate(detail.deadline(), submittedAt));
        if (detail.rawPoints() != null) {
            double raw = detail.rawPoints().doubleValue();
            double max = detail.maxPoints().doubleValue();
            result.put("rawPoints", raw);
            result.put("grade", gradeCalculator.computeGrade(raw, max, detail.deadline(), submittedAt).doubleValue());
            result.put("feedback", detail.feedback());
        }
        return ResponseEntity.ok(result);
    }

    @PutMapping("/submissions/{id}/grade")
    public ResponseEntity<?> grade(@PathVariable long id, @RequestBody Map<String, Object> body) {
        if (body.get("points") == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "points est obligatoire"));
        }
        double points = ((Number) body.get("points")).doubleValue();
        String feedback = (String) body.get("feedback");

        Optional<GradingContext> found = submissionRepository.findGradingContext(id);
        if (found.isEmpty()) {
            return ResponseEntity.status(404).body(Map.of("error", "Soumission introuvable"));
        }
        GradingContext context = found.get();
        double max = context.maxPoints().doubleValue();
        if (points < 0 || points > max) {
            return ResponseEntity.badRequest().body(Map.of("error", "Les points doivent être entre 0 et " + max));
        }

        submissionRepository.updateGrade(id, points, feedback);

        boolean late = gradeCalculator.isLate(context.deadline(), context.submittedAt());
        double grade = gradeCalculator.computeGrade(points, max, context.deadline(), context.submittedAt())
                .doubleValue();

        // notify the student by email
        String fullName = context.studentFullName();
        String firstName = fullName.split(" ")[0];
        String title = context.exerciseTitle();
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom("notes@kilasy.test");
        message.setTo(context.studentEmail());
        message.setSubject("Kilasy : nouvelle note pour " + title);
        String text = "Bonjour " + firstName + ",\n\n"
                + "Ta note pour « " + title + " » est disponible : " + grade + "/20.\n";
        if (feedback != null && !feedback.isBlank()) {
            text += "\nCommentaire de l'enseignant : " + feedback + "\n";
        }
        text += "\nL'équipe Kilasy";
        message.setText(text);
        mailSender.send(message);
        System.out.println("Email de note envoyé à " + context.studentEmail());

        // notify the student by SMS (simulated: the provider is not chosen yet)
        System.out.println("[SMS] " + context.studentPhone() + " : Votre note pour « " + title
                + " » est disponible : " + String.valueOf(grade).replace('.', ',') + "/20.");

        Map<String, Object> result = new HashMap<>();
        result.put("id", id);
        result.put("rawPoints", points);
        result.put("maxPoints", max);
        result.put("grade", grade);
        result.put("late", late);
        result.put("feedback", feedback);
        return ResponseEntity.ok(result);
    }
}
