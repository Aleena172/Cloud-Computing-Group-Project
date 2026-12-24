package profiling;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.cloudwatchlogs.CloudWatchLogsClient;
import software.amazon.awssdk.services.cloudwatchlogs.model.FilterLogEventsRequest;
import software.amazon.awssdk.services.cloudwatchlogs.model.FilterLogEventsResponse;
import software.amazon.awssdk.services.cloudwatchlogs.model.FilteredLogEvent;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

public class ProfileCollectorHandler implements RequestHandler<Map<String, Object>, String> {

    // clients are created once and reused in the next calls
    static CloudWatchLogsClient logs = null;
    static S3Client s3 = null;

    public String handleRequest(Map<String, Object> input, Context context) {

        String functionName = input.get("functionName").toString();
        int memoryMB = Integer.parseInt(input.get("memoryMB").toString());
        String scenario = input.get("scenario").toString();
        long startTime = Instant.parse(input.get("startTime").toString()).toEpochMilli();

        String bucket = System.getenv("BUCKET_NAME");
        if (bucket == null) {
            throw new IllegalStateException("BUCKET_NAME is not set");
        }

        if (logs == null) {
            logs = CloudWatchLogsClient.create();
        }
        if (s3 == null) {
            s3 = S3Client.create();
        }

        // keep only the calls that ran with this memory size
        List<String> lines = readReportLines(functionName, startTime);
        List<ReportLine> reports = new ArrayList<>();
        for (String line : lines) {
            ReportLine report = ReportLine.parse(line);
            if (report != null && report.memorySizeMB == memoryMB) {
                reports.add(report);
            }
        }

        Profile profile = Profile.fromReports(functionName, memoryMB, scenario, reports);
        String json = profile.toJson();

        String key = "profiles/" + functionName + "/" + memoryMB + "/" + scenario + ".json";
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .contentType("application/json")
                .build();
        s3.putObject(request, RequestBody.fromString(json));

        return json;
    }

    // gets all REPORT lines of the function since startTime
    static List<String> readReportLines(String functionName, long startTime) {
        List<String> lines = new ArrayList<>();
        String nextToken = null;

        // CloudWatch returns the results in pages, so we keep asking until there are no more
        do {
            FilterLogEventsRequest request = FilterLogEventsRequest.builder()
                    .logGroupName("/aws/lambda/" + functionName)
                    .filterPattern("REPORT")
                    .startTime(startTime)
                    .nextToken(nextToken)
                    .build();

            FilterLogEventsResponse response = logs.filterLogEvents(request);
            for (FilteredLogEvent event : response.events()) {
                lines.add(event.message());
            }
            nextToken = response.nextToken();
        } while (nextToken != null);

        return lines;
    }
}
