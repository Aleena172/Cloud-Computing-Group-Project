package profiling;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import java.util.Map;

public class CpuFibonacciHandler implements RequestHandler<Map<String, Object>, String> {

    // used to check if this is a cold start
    static boolean isFirstCall = true;

    public String handleRequest(Map<String, Object> input, Context context) {

        boolean coldStart = false;
        if (isFirstCall) {
            coldStart = true;
            isFirstCall = false;
        }

        // which Fibonacci number to calculate
        // fibonacci(37) takes a few hundred ms, like the functions in the paper
        int n = 37;
        if (input != null && input.get("n") != null) {
            n = Integer.parseInt(input.get("n").toString());
        }

        long result = fibonacci(n);

        return "fibonacci(" + n + ") = " + result + ", cold start = " + coldStart;
    }

    // recursive version on purpose, because it does a lot of work for the CPU
    static long fibonacci(int n) {
        if (n <= 1) {
            return n;
        }
        return fibonacci(n - 1) + fibonacci(n - 2);
    }
}