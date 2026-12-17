package hei.school.service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import hei.school.domain.Exercise;
import hei.school.dto.CreateExerciseRequest;
import hei.school.dto.CreatedExercise;
import hei.school.exception.ApiException;
import hei.school.repository.ExerciseRepository;

@Service
public class ExerciseService {

    private static final Logger LOG = LoggerFactory.getLogger(ExerciseService.class);

    private final ExerciseRepository exerciseRepository;
    private final Clock clock;

    public ExerciseService(ExerciseRepository exerciseRepository, Clock clock) {
        this.exerciseRepository = exerciseRepository;
        this.clock = clock;
    }

    public List<Exercise> list() {
        return exerciseRepository.findAll();
    }

    public Exercise get(long id) {
        return exerciseRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Exercice introuvable"));
    }

    public CreatedExercise create(CreateExerciseRequest request) {
        String title = request.title();
        if (title == null || title.trim().isEmpty()) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Le titre est obligatoire");
        }
        if (request.deadline() == null && request.durationMinutes() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST,
                    "Il faut une échéance (format AAAA-MM-JJ), une durée en minutes, ou les deux");
        }
        LocalDate deadline = null;
        if (request.deadline() != null) {
            try {
                deadline = LocalDate.parse(request.deadline());
            } catch (Exception exception) {
                throw new ApiException(HttpStatus.BAD_REQUEST,
                        "L'échéance doit être au format AAAA-MM-JJ");
            }
            if (deadline.isBefore(LocalDate.now(clock))) {
                throw new ApiException(HttpStatus.BAD_REQUEST, "L'échéance doit être dans le futur");
            }
        }
        Integer durationMinutes = request.durationMinutes();
        if (durationMinutes != null && durationMinutes <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "La durée doit être positive");
        }
        double maxPoints = request.maxPoints() == null ? 20 : request.maxPoints();
        if (maxPoints <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Le barème doit être positif");
        }
        // TODO: get the logged-in teacher once authentication exists
        long teacherId = request.teacherId() == null ? 1 : request.teacherId();

        long id = exerciseRepository.create(teacherId, title, request.description(),
                maxPoints, deadline, durationMinutes);
        LOG.info("Nouvel exercice créé : {} (id {})", title, id);
        return new CreatedExercise(id, title, maxPoints, deadline, durationMinutes);
    }
}
