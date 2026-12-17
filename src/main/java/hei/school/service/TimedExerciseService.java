package hei.school.service;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import hei.school.domain.Exercise;
import hei.school.dto.ExerciseStart;
import hei.school.dto.StartExerciseRequest;
import hei.school.dto.StartOutcome;
import hei.school.exception.ApiException;
import hei.school.repository.ExerciseRepository;
import hei.school.repository.StudentRepository;

@Service
public class TimedExerciseService {

    private final ExerciseRepository exerciseRepository;
    private final StudentRepository studentRepository;
    private final Clock clock;

    public TimedExerciseService(
            ExerciseRepository exerciseRepository,
            StudentRepository studentRepository,
            Clock clock) {
        this.exerciseRepository = exerciseRepository;
        this.studentRepository = studentRepository;
        this.clock = clock;
    }

    public StartOutcome start(long exerciseId, StartExerciseRequest request) {
        if (request.studentId() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "studentId est obligatoire");
        }
        long studentId = request.studentId();
        Exercise exercise = exerciseRepository.findById(exerciseId)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Exercice introuvable"));
        Integer duration = exercise.durationMinutes();
        if (duration == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Cet exercice n'est pas minuté");
        }
        if (studentRepository.findById(studentId).isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Étudiant introuvable");
        }
        Optional<LocalDateTime> existingStart = exerciseRepository.findStart(exerciseId, studentId);
        LocalDateTime startedAt;
        boolean created;
        if (existingStart.isEmpty()) {
            startedAt = LocalDateTime.now(clock);
            exerciseRepository.saveStart(exerciseId, studentId, startedAt);
            created = true;
        } else {
            startedAt = existingStart.get();
            created = false;
        }
        ExerciseStart start = new ExerciseStart(
                exerciseId, studentId, startedAt, duration, startedAt.plusMinutes(duration));
        return new StartOutcome(start, created);
    }
}
