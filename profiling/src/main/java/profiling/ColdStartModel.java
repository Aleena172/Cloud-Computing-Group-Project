package profiling;

public class ColdStartModel {

    // AWS Lambda prices used in the paper (US East, x86)
    static final double PRICE_PER_GB_SECOND = 0.0000166667;
    static final double PRICE_PER_REQUEST = 0.0000002;

    // uses the cold-start rate that was measured in the experiment
    static double expectedTimeMs(Profile profile) {
        return expectedTimeMs(profile, profile.coldStartRate);
    }

    // uses a cold-start rate chosen by the user
    static double expectedTimeMs(Profile profile, double coldStartRate) {
        double warmTime = profile.avgWarmDurationMs;

        // if we never saw a cold start for this function, we cannot add its cost
        if (profile.coldInvocations == 0) {
            return warmTime;
        }

        double coldTime = profile.avgInitDurationMs + profile.avgColdDurationMs;
        return (1 - coldStartRate) * warmTime + coldStartRate * coldTime;
    }

    // cost of one call in US dollars
    static double expectedCostUsd(Profile profile, double coldStartRate) {
        double memoryGB = profile.memoryMB / 1024.0;
        double seconds = expectedTimeMs(profile, coldStartRate) / 1000.0;
        return memoryGB * seconds * PRICE_PER_GB_SECOND + PRICE_PER_REQUEST;
    }
}