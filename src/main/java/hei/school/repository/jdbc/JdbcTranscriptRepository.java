package hei.school.repository.jdbc;

import java.sql.Timestamp;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import hei.school.domain.TranscriptRow;
import hei.school.repository.TranscriptRepository;

@Repository
public class JdbcTranscriptRepository implements TranscriptRepository {

    private static final RowMapper<TranscriptRow> TRANSCRIPT_ROW_MAPPER = (rs, rowNum) -> {
        Timestamp submittedAt = rs.getTimestamp("submitted_at");
        Timestamp startedAt = rs.getTimestamp("started_at");
        return new TranscriptRow(
                rs.getString("title"),
                rs.getDate("deadline") == null ? null : rs.getDate("deadline").toLocalDate(),
                rs.getObject("duration_minutes", Integer.class),
                rs.getObject("submission_id", Long.class),
                submittedAt == null ? null : submittedAt.toLocalDateTime(),
                rs.getBigDecimal("raw_points"),
                rs.getBigDecimal("max_points"),
                rs.getString("feedback"),
                startedAt == null ? null : startedAt.toLocalDateTime());
    };

    private final JdbcTemplate jdbcTemplate;

    public JdbcTranscriptRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<TranscriptRow> findTranscriptRows(long studentId) {
        return jdbcTemplate.query(
                "SELECT e.title, e.deadline, e.duration_minutes, e.max_points, "
                        + "s.id AS submission_id, s.submitted_at, s.raw_points, s.feedback, es.started_at "
                        + "FROM exercise e "
                        + "LEFT JOIN submission s ON s.exercise_id = e.id AND s.student_id = ? "
                        + "LEFT JOIN exercise_start es ON es.exercise_id = e.id AND es.student_id = ? "
                        + "ORDER BY e.deadline",
                TRANSCRIPT_ROW_MAPPER,
                studentId, studentId);
    }
}
