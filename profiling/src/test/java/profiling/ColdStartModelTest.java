package profiling;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class ColdStartModelTest {

    static Profile makeProfile() {
        Profile profile = new Profile();
        profile.functionName = "cpu-pi";
        profile.memoryMB = 1024;
        profile.scenario = "frequent";
        profile.warmInvocations = 20;
        profile.avgWarmDurationMs = 200;
        profile.coldInvocations = 5;
        profile.avgColdDurationMs = 300;
        profile.avgInitDurationMs = 600;
        profile.coldStartRate = 0.2;
        return profile;
    }

    @Test
    public void testNoColdStartsGivesWarmTime() {
        assertEquals(200, ColdStartModel.expectedTimeMs(makeProfile(), 0.0), 0.001);
    }

    @Test
    public void testAlwaysColdGivesInitPlusColdTime() {

        assertEquals(900, ColdStartModel.expectedTimeMs(makeProfile(), 1.0), 0.001);
    }

    @Test
    public void testHalfColdIsInTheMiddle() {
        assertEquals(550, ColdStartModel.expectedTimeMs(makeProfile(), 0.5), 0.001);
    }

    @Test
    public void testMeasuredRateIsUsedByDefault() {
        assertEquals(340, ColdStartModel.expectedTimeMs(makeProfile()), 0.001);
    }

    @Test
    public void testNoColdDataGivesWarmTime() {
        Profile profile = makeProfile();
        profile.coldInvocations = 0;

        assertEquals(200, ColdStartModel.expectedTimeMs(profile, 0.5), 0.001);
    }

    @Test
    public void testCost() {
        Profile profile = makeProfile();
        profile.avgWarmDurationMs = 1000;

        // 1 GB for 1 second = 1 GB-second, plus the price of one request
        double expected = 1 * 1 * 0.0000166667 + 0.0000002;
        assertEquals(expected, ColdStartModel.expectedCostUsd(profile, 0.0), 0.000000000001);
    }
}