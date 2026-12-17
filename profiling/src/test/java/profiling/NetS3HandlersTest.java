package profiling;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertThrows;


public class NetS3HandlersTest {

    @Test
    public void testUploadNeedsBucketName() {
        NetS3UploadHandler handler = new NetS3UploadHandler();
        assertThrows(IllegalStateException.class, () -> handler.handleRequest(null, null));
    }

    @Test
    public void testDownloadNeedsBucketName() {
        NetS3DownloadHandler handler = new NetS3DownloadHandler();
        assertThrows(IllegalStateException.class, () -> handler.handleRequest(null, null));
    }
}
