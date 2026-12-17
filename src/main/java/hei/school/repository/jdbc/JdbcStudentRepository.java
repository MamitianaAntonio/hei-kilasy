package hei.school.repository.jdbc;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import hei.school.domain.Student;
import hei.school.repository.StudentRepository;

@Repository
public class JdbcStudentRepository implements StudentRepository {

    private static final RowMapper<Student> STUDENT_ROW_MAPPER = (rs, rowNum) -> new Student(
            rs.getLong("id"),
            rs.getString("reference"),
            rs.getString("full_name"),
            rs.getString("email"),
            rs.getString("phone"),
            rs.getString("cohort"));

    private final JdbcTemplate jdbcTemplate;

    public JdbcStudentRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public List<Student> findAll() {
        return jdbcTemplate.query(
                "SELECT id, reference, full_name, email, phone, cohort FROM student ORDER BY full_name",
                STUDENT_ROW_MAPPER);
    }

    @Override
    public Optional<Student> findById(long id) {
        return jdbcTemplate.query("SELECT * FROM student WHERE id = ?", STUDENT_ROW_MAPPER, id)
                .stream()
                .findFirst();
    }
}
