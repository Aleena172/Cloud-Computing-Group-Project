package profiling;

import org.junit.jupiter.api.Test;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class CpuKeygenHandlerTest {

    @Test
    public void testKeyIs256Bits() {
        byte[] key = CpuKeygenHandler.makeSecretKey("password", 1000);

        assertEquals(32, key.length);
    }

    @Test
    public void testSamePasswordGivesSameKey() {
        byte[] key1 = CpuKeygenHandler.makeSecretKey("password", 1000);
        byte[] key2 = CpuKeygenHandler.makeSecretKey("password", 1000);

        assertTrue(Arrays.equals(key1, key2));
    }

    @Test
    public void testHandlerReturnsResult() {
        CpuKeygenHandler handler = new CpuKeygenHandler();

        // use fewer iterations so the test runs fast
        Map<String, Object> input = new HashMap<>();
        input.put("iterations", 1000);

        String result = handler.handleRequest(input, null);
        System.out.println(result);

        assertTrue(result.startsWith("key length = 32 bytes"));
    }
}