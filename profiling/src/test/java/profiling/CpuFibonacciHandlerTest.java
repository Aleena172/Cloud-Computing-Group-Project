package profiling;

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CpuFibonacciHandlerTest {

    @Test
    public void testSmallFibonacciNumbers() {
        // known values: 0, 1, 1, 2, 3, 5, 8, 13, 21, 34, 55
        assertEquals(0, CpuFibonacciHandler.fibonacci(0));
        assertEquals(1, CpuFibonacciHandler.fibonacci(1));
        assertEquals(55, CpuFibonacciHandler.fibonacci(10));
    }

    @Test
    public void testHandlerReturnsResult() {
        CpuFibonacciHandler handler = new CpuFibonacciHandler();

        Map<String, Object> input = new HashMap<>();
        input.put("n", 20);

        String result = handler.handleRequest(input, null);
        System.out.println(result);

        // fibonacci(20) is 6765
        assertTrue(result.startsWith("fibonacci(20) = 6765"));
    }
}