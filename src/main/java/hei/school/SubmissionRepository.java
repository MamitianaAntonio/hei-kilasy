package hei.school;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface SubmissionRepository {

    boolean existsFor(long exerciseId, long studentId);

    long create(long exerciseId, long studentId, String content, String repoUrl,
                LocalDateTime submittedAt);

    Optional<SubmissionDetail> findDetail(long id);

    Optional<GradingContext> findGradingContext(long id);

    void updateGrade(long id, double rawPoints, String feedback);

    List<GradeExportRow> findGradeExportRows();
}
