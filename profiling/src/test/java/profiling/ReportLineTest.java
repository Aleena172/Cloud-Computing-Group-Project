package profiling;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ReportLineTest {

    static final String WARM_LINE = "REPORT RequestId: 1a2b3c\tDuration: 254.31 ms\tBilled Duration: 255 ms\tMemory Size: 1024 MB\tMax Memory Used: 90 MB\t";
    static final String COLD_LINE = "REPORT RequestId: 4d5e6f\tDuration: 301.80 ms\tBilled Duration: 302 ms\tMemory Size: 1024 MB\tMax Memory Used: 95 MB\tInit Duration: 612.40 ms\t";

    @Test
    public void testWarmLine() {
        ReportLine report = ReportLine.parse(WARM_LINE);

        assertEquals(254.31, report.durationMs);
        assertEquals(1024, report.memorySizeMB);
        assertFalse(report.coldStart);
        assertEquals(0, report.initDurationMs);
    }

    @Test
    public void testColdLine() {
        ReportLine report = ReportLine.parse(COLD_LINE);

        assertEquals(301.80, report.durationMs);
        assertEquals(1024, report.memorySizeMB);
        assertTrue(report.coldStart);
        assertEquals(612.40, report.initDurationMs);
    }

    @Test
    public void testOtherLinesAreIgnored() {
        assertNull(ReportLine.parse("START RequestId: 1a2b3c Version: $LATEST"));
        assertNull(ReportLine.parse("pi = 3.14, cold start = false"));
    }
}
