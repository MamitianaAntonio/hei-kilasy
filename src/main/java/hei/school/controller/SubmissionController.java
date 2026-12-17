package hei.school.controller;

import java.util.LinkedHashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import hei.school.dto.GradeRequest;
import hei.school.dto.GradedSubmission;
import hei.school.dto.SubmissionReceipt;
import hei.school.dto.SubmissionView;
import hei.school.dto.SubmitSubmissionRequest;
import hei.school.service.SubmissionService;

@RestController
public class SubmissionController {

    private final SubmissionService submissionService;

    public SubmissionController(SubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping("/exercises/{id}/submissions")
    public ResponseEntity<SubmissionReceipt> submit(@PathVariable long id,
                                                    @RequestBody SubmitSubmissionRequest request) {
        return ResponseEntity.status(201).body(submissionService.submit(id, request));
    }

    @GetMapping("/submissions/{id}")
    public Map<String, Object> get(@PathVariable long id) {
        SubmissionView view = submissionService.get(id);
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("id", view.id());
        result.put("exercise", view.exercise());
        result.put("studentId", view.studentId());
        result.put("content", view.content());
        result.put("repoUrl", view.repoUrl());
        result.put("submittedAt", view.submittedAt());
        result.put("late", view.late());
        if (view.rawPoints() != null) {
            result.put("rawPoints", view.rawPoints());
            result.put("grade", view.grade());
            result.put("feedback", view.feedback());
        }
        return result;
    }

    @PutMapping("/submissions/{id}/grade")
    public GradedSubmission grade(@PathVariable long id, @RequestBody GradeRequest request) {
        return submissionService.grade(id, request);
    }
}
