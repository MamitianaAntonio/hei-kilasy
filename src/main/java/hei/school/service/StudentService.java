package hei.school.service;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import hei.school.domain.Student;
import hei.school.exception.ApiException;
import hei.school.repository.StudentRepository;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    private final TranscriptService transcriptService;

    public StudentService(StudentRepository studentRepository, TranscriptService transcriptService) {
        this.studentRepository = studentRepository;
        this.transcriptService = transcriptService;
    }

    public List<Student> list() {
        return studentRepository.findAll();
    }

    public Map<String, Object> transcript(long studentId) {
        return transcriptService.build(studentId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Étudiant introuvable"));
    }
}
