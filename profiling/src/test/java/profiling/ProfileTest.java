package profiling;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ProfileTest {

    @Test
    public void testAverages() {
        List<ReportLine> reports = new ArrayList<>();
        // 1 cold call and 3 warm calls
        reports.add(ReportLine.parse("REPORT RequestId: a\tDuration: 300.00 ms\tBilled Duration: 300 ms\tMemory Size: 512 MB\tMax Memory Used: 90 MB\tInit Duration: 600.00 ms\t"));
        reports.add(ReportLine.parse("REPORT RequestId: b\tDuration: 200.00 ms\tBilled Duration: 200 ms\tMemory Size: 512 MB\tMax Memory Used: 90 MB\t"));
        reports.add(ReportLine.parse("REPORT RequestId: c\tDuration: 210.00 ms\tBilled Duration: 210 ms\tMemory Size: 512 MB\tMax Memory Used: 90 MB\t"));
        reports.add(ReportLine.parse("REPORT RequestId: d\tDuration: 220.00 ms\tBilled Duration: 220 ms\tMemory Size: 512 MB\tMax Memory Used: 90 MB\t"));

        Profile profile = Profile.fromReports("cpu-pi", 512, "frequent", reports);

        assertEquals(3, profile.warmInvocations);
        assertEquals(210.0, profile.avgWarmDurationMs);
        assertEquals(1, profile.coldInvocations);
        assertEquals(300.0, profile.avgColdDurationMs);
        assertEquals(600.0, profile.avgInitDurationMs);
        // 1 cold call out of 4
        assertEquals(0.25, profile.coldStartRate);
    }

    @Test
    public void testNoReports() {
        Profile profile = Profile.fromReports("cpu-pi", 512, "frequent", new ArrayList<>());

        assertEquals(0, profile.warmInvocations);
        assertEquals(0, profile.coldInvocations);
        assertEquals(0.0, profile.coldStartRate);
    }

    @Test
    public void testJson() {
        List<ReportLine> reports = new ArrayList<>();
        reports.add(ReportLine.parse("REPORT RequestId: b\tDuration: 200.00 ms\tBilled Duration: 200 ms\tMemory Size: 512 MB\tMax Memory Used: 90 MB\t"));

        String json = Profile.fromReports("cpu-pi", 512, "frequent", reports).toJson();
        System.out.println(json);

        assertTrue(json.contains("\"functionName\": \"cpu-pi\""));
        assertTrue(json.contains("\"avgWarmDurationMs\": 200.0"));
    }
}
