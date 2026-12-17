package hei.school;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ExportController {

    private final GradeExportService gradeExportService;

    public ExportController(GradeExportService gradeExportService) {
        this.gradeExportService = gradeExportService;
    }

    @GetMapping("/exports/grades.csv")
    public ResponseEntity<String> export() {
        return ResponseEntity.ok()
                .header("Content-Type", "text/csv; charset=UTF-8")
                .header("Content-Disposition", "attachment; filename=\"notes-kilasy.csv\"")
                .body(gradeExportService.buildCsv());
    }
}
