package hei.school.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Clock;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;
import hei.school.domain.GradeCalculator;
import hei.school.domain.Student;
import hei.school.domain.TranscriptRow;
import hei.school.repository.StudentRepository;
import hei.school.repository.TranscriptRepository;

/**
 * Grade transcript of a student.
 */
@Service
public class TranscriptService {

    private final StudentRepository studentRepository;
    private final TranscriptRepository transcriptRepository;
    private final GradeCalculator gradeCalculator;
    private final Clock clock;

    public TranscriptService(
            StudentRepository studentRepository,
            TranscriptRepository transcriptRepository,
            GradeCalculator gradeCalculator,
            Clock clock) {
        this.studentRepository = studentRepository;
        this.transcriptRepository = transcriptRepository;
        this.gradeCalculator = gradeCalculator;
        this.clock = clock;
    }

    public Optional<Map<String, Object>> build(long studentId) {
        Optional<Student> studentOpt = studentRepository.findById(studentId);
        if (studentOpt.isEmpty()) {
            return Optional.empty();
        }
        Student student = studentOpt.get();
        List<TranscriptRow> rows = transcriptRepository.findTranscriptRows(studentId);

        List<Map<String, Object>> lines = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;
        int graded = 0;
        LocalDate today = LocalDate.now(clock);
        for (TranscriptRow row : rows) {
            Map<String, Object> line = new LinkedHashMap<>();
            LocalDate deadline = row.deadline();
            line.put("exercise", row.exerciseTitle());
            line.put("deadline", deadline);
            if (row.durationMinutes() != null) {
                line.put("durationMinutes", row.durationMinutes());
            }

            if (row.submissionId() == null) {
                if (deadline != null && deadline.isBefore(today)) {
                    line.put("status", "NON RENDU");
                } else {
                    line.put("status", "À RENDRE");
                }
                line.put("grade", null);
            } else {
                LocalDateTime submittedAt = row.submittedAt();
                line.put("submittedAt", submittedAt);
                line.put("late", gradeCalculator.isLate(deadline, submittedAt));
                if (row.durationMinutes() != null && row.startedAt() != null) {
                    line.put("timeUsedMinutes", Duration.between(row.startedAt(), submittedAt).toMinutes());
                }
                if (row.rawPoints() == null) {
                    line.put("status", "EN ATTENTE DE CORRECTION");
                    line.put("grade", null);
                } else {
                    BigDecimal grade = gradeCalculator.computeGrade(
                            row.rawPoints().doubleValue(),
                            row.maxPoints().doubleValue(),
                            deadline,
                            submittedAt);
                    line.put("status", "CORRIGÉ");
                    line.put("grade", grade);
                    line.put("feedback", row.feedback());
                    total = total.add(grade);
                    graded++;
                }
            }
            lines.add(line);
        }

        Map<String, Object> report = new LinkedHashMap<>();
        report.put("reference", student.reference());
        report.put("student", student.fullName());
        report.put("email", student.email());
        report.put("cohort", student.cohort());
        report.put("exercises", lines);
        report.put("average", graded == 0
                ? null
                : total.divide(new BigDecimal(graded), 2, RoundingMode.HALF_UP));
        return Optional.of(report);
    }
}
