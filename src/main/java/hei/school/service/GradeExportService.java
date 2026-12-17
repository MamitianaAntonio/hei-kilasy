package hei.school.service;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.stereotype.Service;
import hei.school.domain.GradeCalculator;
import hei.school.domain.GradeExportRow;
import hei.school.repository.SubmissionRepository;

/**
 * Grades export for the registrar's office (opened in Excel, semicolon separator).
 */
@Service
public class GradeExportService {

    private final SubmissionRepository submissionRepository;
    private final GradeCalculator gradeCalculator;

    public GradeExportService(SubmissionRepository submissionRepository, GradeCalculator gradeCalculator) {
        this.submissionRepository = submissionRepository;
        this.gradeCalculator = gradeCalculator;
    }

    public String buildCsv() {
        List<GradeExportRow> rows = submissionRepository.findGradeExportRows();
        StringBuilder csv = new StringBuilder();
        csv.append("reference;etudiant;email;promotion;exercice;echeance;soumis_le;en_retard;note_sur_20\n");
        for (GradeExportRow row : rows) {
            String note = "";
            if (row.rawPoints() != null) {
                BigDecimal grade = gradeCalculator.computeGrade(
                        row.rawPoints().doubleValue(),
                        row.maxPoints().doubleValue(),
                        row.deadline(),
                        row.submittedAt());
                note = grade.toPlainString().replace('.', ',');
            }
            csv.append(row.reference()).append(';')
                    .append(row.fullName()).append(';')
                    .append(row.email()).append(';')
                    .append(row.cohort()).append(';')
                    .append(row.title()).append(';')
                    .append(row.deadline() == null ? "" : row.deadline()).append(';')
                    .append(row.submittedAt()).append(';')
                    .append(row.late() ? "oui" : "non").append(';')
                    .append(note).append('\n');
        }
        return csv.toString();
    }
}
