package profiling;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import java.util.Map;

public class CpuPiHandler implements RequestHandler<Map<String, Object>, String> {

    // used to check if this is a cold start
    static boolean isFirstCall = true;

    public String handleRequest(Map<String, Object> input, Context context) {

        boolean coldStart = false;
        if (isFirstCall) {
            coldStart = true;
            isFirstCall = false;
        }

        // number of steps to calculate pi
        long steps = 1000;
        if (input != null && input.get("steps") != null) {
            steps = Long.parseLong(input.get("steps").toString());
        }

        // calculate pi using the Leibniz formula
        double pi = 0;
        for (long i = 0; i < steps; i++) {
            if (i % 2 == 0) {
                pi = pi + 4.0 / (2 * i + 1);
            } else {
                pi = pi - 4.0 / (2 * i + 1);
            }
        }

        return "pi = " + pi + ", cold start = " + coldStart;
    }
}