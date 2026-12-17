package hei.school.repository;

import java.util.List;
import hei.school.domain.TranscriptRow;

public interface TranscriptRepository {

    List<TranscriptRow> findTranscriptRows(long studentId);
}
