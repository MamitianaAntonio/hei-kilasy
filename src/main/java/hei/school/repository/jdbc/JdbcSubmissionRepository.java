package hei.school.repository.jdbc;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import hei.school.domain.GradeExportRow;
import hei.school.domain.GradingContext;
import hei.school.domain.SubmissionDetail;
import hei.school.repository.SubmissionRepository;

@Repository
public class JdbcSubmissionRepository implements SubmissionRepository {

    private static final RowMapper<SubmissionDetail> DETAIL_ROW_MAPPER = (rs, rowNum) -> new SubmissionDetail(
            rs.getLong("id"),
            rs.getString("title"),
            rs.getLong("student_id"),
            rs.getString("content"),
            rs.getString("repo_url"),
            rs.getTimestamp("submitted_at").toLocalDateTime(),
            rs.getDate("deadline") == null ? null : rs.getDate("deadline").toLocalDate(),
            rs.getBigDecimal("max_points"),
            rs.getBigDecimal("raw_points"),
            rs.getString("feedback"));

    private static final RowMapper<GradingContext> GRADING_ROW_MAPPER = (rs, rowNum) -> {
        LocalDateTime submittedAt = rs.getTimestamp("submitted_at").toLocalDateTime();
        return new GradingContext(
                rs.getLong("id"),
                rs.getString("title"),
                rs.getDate("deadline") == null ? null : rs.getDate("deadline").toLocalDate(),
                rs.getBigDecimal("max_points"),
                submittedAt,
                rs.getString("full_name"),
                rs.getString("email"),
                rs.getString("phone"));
    };

    private static final RowMapper<GradeExportRow> EXPORT_ROW_MAPPER = (rs, rowNum) -> new GradeExportRow(
            rs.getString("reference"),
            rs.getString("full_name"),
            rs.getString("email"),
            rs.getString("cohort"),
            rs.getString("title"),
            rs.getDate("deadline") == null ? null : rs.getDate("deadline").toLocalDate(),
            rs.getTimestamp("submitted_at").toLocalDateTime(),
            rs.getBigDecimal("raw_points"),
            rs.getBigDecimal("max_points"),
            rs.getBoolean("late"));

    private final JdbcTemplate jdbcTemplate;

    public JdbcSubmissionRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public boolean existsFor(long exerciseId, long studentId) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT count(*) FROM submission WHERE exercise_id = ? AND student_id = ?",
                Integer.class, exerciseId, studentId);
        return count != null && count > 0;
    }

    @Override
    public long create(long exerciseId, long studentId, String content, String repoUrl,
                       LocalDateTime submittedAt) {
        Long id = jdbcTemplate.queryForObject(
                "INSERT INTO submission (exercise_id, student_id, content, repo_url, submitted_at) "
                        + "VALUES (?, ?, ?, ?, ?) RETURNING id",
                Long.class,
                exerciseId, studentId, content, repoUrl, Timestamp.valueOf(submittedAt));
        return id == null ? 0 : id;
    }

    @Override
    public Optional<SubmissionDetail> findDetail(long id) {
        return jdbcTemplate.query(
                        "SELECT s.id, s.student_id, s.content, s.repo_url, s.submitted_at, "
                                + "s.raw_points, s.feedback, e.title, e.deadline, e.max_points "
                                + "FROM submission s JOIN exercise e ON e.id = s.exercise_id WHERE s.id = ?",
                        DETAIL_ROW_MAPPER, id)
                .stream()
                .findFirst();
    }

    @Override
    public Optional<GradingContext> findGradingContext(long id) {
        return jdbcTemplate.query(
                        "SELECT s.id, s.submitted_at, e.title, e.deadline, e.max_points, "
                                + "st.full_name, st.email, st.phone "
                                + "FROM submission s "
                                + "JOIN exercise e ON e.id = s.exercise_id "
                                + "JOIN student st ON st.id = s.student_id "
                                + "WHERE s.id = ?",
                        GRADING_ROW_MAPPER, id)
                .stream()
                .findFirst();
    }

    @Override
    public void updateGrade(long id, double rawPoints, String feedback) {
        jdbcTemplate.update(
                "UPDATE submission SET raw_points = ?, feedback = ?, graded_at = now() WHERE id = ?",
                rawPoints, feedback, id);
    }

    @Override
    public List<GradeExportRow> findGradeExportRows() {
        return jdbcTemplate.query(
                "SELECT st.reference, st.full_name, st.email, st.cohort, e.title, e.deadline, "
                        + "s.submitted_at, s.raw_points, e.max_points, "
                        + "(s.submitted_at::date > e.deadline) AS late "
                        + "FROM submission s "
                        + "JOIN student st ON st.id = s.student_id "
                        + "JOIN exercise e ON e.id = s.exercise_id "
                        + "ORDER BY st.full_name, e.deadline",
                EXPORT_ROW_MAPPER);
    }
}
