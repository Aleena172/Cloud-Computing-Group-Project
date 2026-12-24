package profiling;

import java.util.List;

// Average warm and cold times for one function at one memory size
public class Profile {

    String functionName;
    int memoryMB;
    String scenario;

    int warmInvocations;
    double avgWarmDurationMs;

    int coldInvocations;
    double avgColdDurationMs;
    double avgInitDurationMs;

    double coldStartRate;

    static Profile fromReports(String functionName, int memoryMB, String scenario, List<ReportLine> reports) {
        Profile profile = new Profile();
        profile.functionName = functionName;
        profile.memoryMB = memoryMB;
        profile.scenario = scenario;

        double warmTotal = 0;
        double coldTotal = 0;
        double initTotal = 0;

        for (ReportLine report : reports) {
            if (report.coldStart) {
                profile.coldInvocations++;
                coldTotal = coldTotal + report.durationMs;
                initTotal = initTotal + report.initDurationMs;
            } else {
                profile.warmInvocations++;
                warmTotal = warmTotal + report.durationMs;
            }
        }

        if (profile.warmInvocations > 0) {
            profile.avgWarmDurationMs = warmTotal / profile.warmInvocations;
        }
        if (profile.coldInvocations > 0) {
            profile.avgColdDurationMs = coldTotal / profile.coldInvocations;
            profile.avgInitDurationMs = initTotal / profile.coldInvocations;
        }

        int total = profile.warmInvocations + profile.coldInvocations;
        if (total > 0) {
            profile.coldStartRate = (double) profile.coldInvocations / total;
        }

        return profile;
    }

    String toJson() {
        return "{\n"
                + "  \"functionName\": \"" + functionName + "\",\n"
                + "  \"memoryMB\": " + memoryMB + ",\n"
                + "  \"scenario\": \"" + scenario + "\",\n"
                + "  \"warmInvocations\": " + warmInvocations + ",\n"
                + "  \"avgWarmDurationMs\": " + round(avgWarmDurationMs) + ",\n"
                + "  \"coldInvocations\": " + coldInvocations + ",\n"
                + "  \"avgColdDurationMs\": " + round(avgColdDurationMs) + ",\n"
                + "  \"avgInitDurationMs\": " + round(avgInitDurationMs) + ",\n"
                + "  \"coldStartRate\": " + round(coldStartRate) + "\n"
                + "}";
    }

    static double round(double value) {
        return Math.round(value * 100) / 100.0;
    }
}
