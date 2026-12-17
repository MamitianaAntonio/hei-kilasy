package hei.school.service;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import hei.school.domain.Exercise;
import hei.school.domain.GradeCalculator;
import hei.school.domain.GradingContext;
import hei.school.domain.SubmissionDetail;
import hei.school.dto.GradeRequest;
import hei.school.dto.GradedSubmission;
import hei.school.dto.SubmissionReceipt;
import hei.school.dto.SubmissionView;
import hei.school.dto.SubmitSubmissionRequest;
import hei.school.exception.ApiException;
import hei.school.notification.GradeNotification;
import hei.school.notification.GradeNotificationService;
import hei.school.repository.ExerciseRepository;
import hei.school.repository.StudentRepository;
import hei.school.repository.SubmissionRepository;

@Service
public class SubmissionService {

    private final ExerciseRepository exerciseRepository;
    private final StudentRepository studentRepository;
    private final SubmissionRepository submissionRepository;
    private final GradeCalculator gradeCalculator;
    private final GradeNotificationService notificationService;
    private final Clock clock;

    public SubmissionService(
            ExerciseRepository exerciseRepository,
            StudentRepository studentRepository,
            SubmissionRepository submissionRepository,
            GradeCalculator gradeCalculator,
            GradeNotificationService notificationService,
            Clock clock) {
        this.exerciseRepository = exerciseRepository;
        this.studentRepository = studentRepository;
        this.submissionRepository = submissionRepository;
        this.gradeCalculator = gradeCalculator;
        this.notificationService = notificationService;
        this.clock = clock;
    }

    public SubmissionReceipt submit(long exerciseId, SubmitSubmissionRequest request) {
        if (request.studentId() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "studentId est obligatoire");
        }
        long studentId = request.studentId();
        String content = request.content();
        String repoUrl = request.repoUrl();
        if ((content == null || content.isBlank()) && (repoUrl == null || repoUrl.isBlank())) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Il faut du code ou un lien vers un dépôt GitHub");
        }
        if (repoUrl != null && !repoUrl.isBlank() && !repoUrl.startsWith("https://github.com/")) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Le lien doit pointer vers GitHub");
        }

        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Exercice introuvable"));
        if (studentRepository.findById(studentId).isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Étudiant introuvable");
        }
        if (submissionRepository.existsFor(exerciseId, studentId)) {
            throw new ApiException(HttpStatus.CONFLICT, "Cet étudiant a déjà soumis cet exercice");
        }

        LocalDate deadline = exercise.deadline();
        Integer duration = exercise.durationMinutes();
        LocalDateTime now = LocalDateTime.now(clock);
        if (duration != null) {
            Optional<LocalDateTime> startedAtOpt = exerciseRepository.findStart(exerciseId, studentId);
            if (startedAtOpt.isEmpty()) {
                throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                        "Cet exercice est minuté : démarrez-le avec POST /exercises/" + exerciseId
                                + "/start avant de soumettre");
            }
            LocalDateTime startedAt = startedAtOpt.get();
            if (now.isAfter(startedAt.plusMinutes(duration))) {
                throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY,
                        "Temps écoulé : l'exercice durait " + duration + " minutes et a été démarré à " + startedAt);
            }
        }
        boolean late = gradeCalculator.isLate(deadline, now);

        long submissionId = submissionRepository.create(exerciseId, studentId, content, repoUrl, now);
        return new SubmissionReceipt(submissionId, now, late,
                late ? "Soumission enregistrée, mais en retard" : "Soumission enregistrée");
    }

    public SubmissionView get(long id) {
        SubmissionDetail detail = submissionRepository.findDetail(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Soumission introuvable"));
        LocalDateTime submittedAt = detail.submittedAt();
        boolean late = gradeCalculator.isLate(detail.deadline(), submittedAt);
        Double rawPoints = null;
        Double grade = null;
        String feedback = null;
        if (detail.rawPoints() != null) {
            rawPoints = detail.rawPoints().doubleValue();
            double max = detail.maxPoints().doubleValue();
            grade = gradeCalculator.computeGrade(rawPoints, max, detail.deadline(), submittedAt).doubleValue();
            feedback = detail.feedback();
        }
        return new SubmissionView(detail.id(), detail.exercise(), detail.studentId(), detail.content(),
                detail.repoUrl(), submittedAt, late, rawPoints, grade, feedback);
    }

    public GradedSubmission grade(long id, GradeRequest request) {
        if (request.points() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "points est obligatoire");
        }
        double points = request.points();
        String feedback = request.feedback();

        GradingContext context = submissionRepository.findGradingContext(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Soumission introuvable"));
        double max = context.maxPoints().doubleValue();
        if (points < 0 || points > max) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Les points doivent être entre 0 et " + max);
        }

        submissionRepository.updateGrade(id, points, feedback);

        boolean late = gradeCalculator.isLate(context.deadline(), context.submittedAt());
        BigDecimal grade = gradeCalculator.computeGrade(points, max, context.deadline(), context.submittedAt());

        notificationService.notifyStudent(new GradeNotification(
                context.studentFullName(),
                context.studentEmail(),
                context.studentPhone(),
                context.exerciseTitle(),
                grade,
                feedback));

        return new GradedSubmission(id, points, max, grade.doubleValue(), late, feedback);
    }
}
