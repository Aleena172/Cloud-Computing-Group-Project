package profiling;

import org.junit.jupiter.api.Test;
import java.io.File;
import java.util.HashMap;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class IoDiskHandlerTest {

    @Test
    public void testWriteAndReadSameSize() throws Exception {
        File file = File.createTempFile("test", ".dat");

        IoDiskHandler.writeFile(file, 2);
        long bytesRead = IoDiskHandler.readFile(file);
        file.delete();

        assertEquals(2 * 1024 * 1024, bytesRead);
    }

    @Test
    public void testHandlerReturnsResult() {
        IoDiskHandler handler = new IoDiskHandler();

        // use a small file so the test runs fast
        Map<String, Object> input = new HashMap<>();
        input.put("sizeMB", 1);

        String result = handler.handleRequest(input, null);
        System.out.println(result);

        assertTrue(result.startsWith("wrote and read 1 MB"));
    }
}