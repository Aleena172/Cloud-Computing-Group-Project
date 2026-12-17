package profiling;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import java.util.Map;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.S3Exception;

public class NetS3DownloadHandler implements RequestHandler<Map<String, Object>, String> {

    // used to check if this is a cold start
    static boolean isFirstCall = true;

    // the S3 client is created once and reused in the next calls
    static S3Client s3 = null;

    // the test file is always 10 MB
    static final String FILE_KEY = "benchmark/download-test.dat";
    static final int FILE_SIZE_MB = 10;

    public String handleRequest(Map<String, Object> input, Context context) {

        boolean coldStart = false;
        if (isFirstCall) {
            coldStart = true;
            isFirstCall = false;
        }

        String bucket = System.getenv("BUCKET_NAME");
        if (bucket == null) {
            throw new IllegalStateException("BUCKET_NAME is not set");
        }

        if (s3 == null) {
            s3 = S3Client.create();
        }

        if (!fileExists(s3, bucket, FILE_KEY)) {
            byte[] data = new byte[FILE_SIZE_MB * 1024 * 1024];
            NetS3UploadHandler.uploadFile(s3, bucket, FILE_KEY, data);
        }

        byte[] downloaded = downloadFile(s3, bucket, FILE_KEY);

        return "downloaded " + (downloaded.length / (1024 * 1024)) + " MB, cold start = " + coldStart;
    }

    static byte[] downloadFile(S3Client s3, String bucket, String key) {
        GetObjectRequest request = GetObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();
        return s3.getObjectAsBytes(request).asByteArray();
    }

    static boolean fileExists(S3Client s3, String bucket, String key) {
        HeadObjectRequest request = HeadObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();
        try {
            s3.headObject(request);
            return true;
        } catch (S3Exception e) {
            if (e.statusCode() == 404) {
                return false;
            }
            throw e;
        }
    }
}
