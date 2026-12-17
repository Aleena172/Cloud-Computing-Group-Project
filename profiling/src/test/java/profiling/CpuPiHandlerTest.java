package profiling;

import org.junit.jupiter.api.Test;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CpuPiHandlerTest {

    @Test
    public void testPiIsCorrect() {
        CpuPiHandler handler = new CpuPiHandler();

        // use fewer steps so the test runs fast
        Map<String, Object> input = new HashMap<>();
        input.put("steps", 1000000);

        String result = handler.handleRequest(input, null);
        System.out.println(result);

        // after 1 million steps pi should start with 3.14
        assertTrue(result.startsWith("pi = 3.14"));
    }
}