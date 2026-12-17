package hei.school.repository.jdbc;

import java.sql.Date;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import hei.school.domain.Exercise;
import hei.school.repository.ExerciseRepository;

@Repository
public class JdbcExerciseRepository implements ExerciseRepository {

    private static final RowMapper<Exercise> EXERCISE_ROW_MAPPER = (rs, rowNum) -> new Exercise(
            rs.getLong("id"),
            rs.getLong("teacher_id"),
            rs.getString("title"),
            rs.getString("description"),
            rs.getDouble("max_points"),
            rs.getDate("deadline") == null ? null : rs.getDate("deadline").toLocalDate(),
            rs.getObject("duration_minutes", Integer.class));

    private final JdbcTemplate jdbcTemplate;

    public JdbcExerciseRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Exercise> findAll() {
        return jdbcTemplate.query("SELECT * FROM exercise ORDER BY deadline", EXERCISE_ROW_MAPPER);
    }

    @Override
    public Optional<Exercise> findById(long id) {
        return jdbcTemplate.query("SELECT * FROM exercise WHERE id = ?", EXERCISE_ROW_MAPPER, id)
                .stream()
                .findFirst();
    }

    @Override
    public long create(long teacherId, String title, String description, double maxPoints,
                       LocalDate deadline, Integer durationMinutes) {
        Long id = jdbcTemplate.queryForObject(
                "INSERT INTO exercise (teacher_id, title, description, max_points, deadline, duration_minutes) "
                        + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id",
                Long.class,
                teacherId, title, description, maxPoints,
                deadline == null ? null : Date.valueOf(deadline), durationMinutes);
        return id == null ? 0 : id;
    }

    @Override
    public Optional<LocalDateTime> findStart(long exerciseId, long studentId) {
        List<Timestamp> rows = jdbcTemplate.query(
                "SELECT started_at FROM exercise_start WHERE exercise_id = ? AND student_id = ?",
                (rs, rowNum) -> rs.getTimestamp("started_at"),
                exerciseId, studentId);
        return rows.stream()
                .findFirst()
                .map(Timestamp::toLocalDateTime);
    }

    @Override
    public void saveStart(long exerciseId, long studentId, LocalDateTime startedAt) {
        jdbcTemplate.update(
                "INSERT INTO exercise_start (exercise_id, student_id, started_at) VALUES (?, ?, ?)",
                exerciseId, studentId, Timestamp.valueOf(startedAt));
    }
}
