package hei.school;

import java.util.List;

public interface TranscriptRepository {

    List<TranscriptRow> findTranscriptRows(long studentId);
}
