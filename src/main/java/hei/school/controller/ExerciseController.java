package hei.school.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import hei.school.domain.Exercise;
import hei.school.dto.CreateExerciseRequest;
import hei.school.dto.CreatedExercise;
import hei.school.dto.ExerciseStart;
import hei.school.dto.StartExerciseRequest;
import hei.school.dto.StartOutcome;
import hei.school.service.ExerciseService;
import hei.school.service.TimedExerciseService;

@RestController
public class ExerciseController {

    private final ExerciseService exerciseService;
    private final TimedExerciseService timedExerciseService;

    public ExerciseController(
            ExerciseService exerciseService,
            TimedExerciseService timedExerciseService) {
        this.exerciseService = exerciseService;
        this.timedExerciseService = timedExerciseService;
    }

    @GetMapping("/exercises")
    public List<Exercise> list() {
        return exerciseService.list();
    }

    @GetMapping("/exercises/{id}")
    public Exercise get(@PathVariable long id) {
        return exerciseService.get(id);
    }

    @PostMapping("/exercises")
    public ResponseEntity<CreatedExercise> create(@RequestBody CreateExerciseRequest request) {
        return ResponseEntity.status(201).body(exerciseService.create(request));
    }

    @PostMapping("/exercises/{id}/start")
    public ResponseEntity<ExerciseStart> start(@PathVariable long id,
                                               @RequestBody StartExerciseRequest request) {
        StartOutcome outcome = timedExerciseService.start(id, request);
        return ResponseEntity.status(outcome.created() ? 201 : 200).body(outcome.start());
    }
}
