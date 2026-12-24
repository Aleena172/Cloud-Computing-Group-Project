package profiling;

public class ReportLine {

    double durationMs;
    double initDurationMs;
    int memorySizeMB;
    boolean coldStart;

    // returns null if the line is not a REPORT line
    static ReportLine parse(String line) {
        if (line == null || !line.startsWith("REPORT")) {
            return null;
        }

        ReportLine report = new ReportLine();

        report.durationMs = findNumber(line, "Duration: ");
        report.memorySizeMB = (int) findNumber(line, "Memory Size: ");

        double init = findNumber(line, "Init Duration: ");
        if (init >= 0) {
            report.coldStart = true;
            report.initDurationMs = init;
        } else {
            report.coldStart = false;
            report.initDurationMs = 0;
        }

        return report;
    }

    // finds the number written after the label, returns -1 if the label is not there
    static double findNumber(String line, String label) {
        int index = line.indexOf(label);
        if (index == -1) {
            return -1;
        }
        int start = index + label.length();
        int end = line.indexOf(" ", start);
        if (end == -1) {
            end = line.length();
        }
        return Double.parseDouble(line.substring(start, end).trim());
    }
}
