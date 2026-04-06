# DDT Backend

## Task Summary PDF

This module generates a task summary PDF from detection records, uploads it to MinIO, and records the URL in `detect_task_report`.

### Configuration

- `dify.bots.TaskSummary` for AI analysis.
- `pdf.font-path` and `pdf.font-family` for Chinese font rendering.
- `summary.video-frame-interval-seconds` for video frame sampling.

### Quick Test

```bash
mvn -q -DskipTests=false test -Dtest=TaskPdfGeneratorTest
```
