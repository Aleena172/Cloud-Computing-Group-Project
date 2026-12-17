package profiling;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import java.util.Map;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

public class NetS3UploadHandler implements RequestHandler<Map<String, Object>, String> {

    // used to check if this is a cold start
    static boolean isFirstCall = true;

    // the S3 client is created once and reused in the next calls
    static S3Client s3 = null;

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

        int sizeMB = 10;
        if (input != null && input.get("sizeMB") != null) {
            sizeMB = Integer.parseInt(input.get("sizeMB").toString());
        }

        if (s3 == null) {
            s3 = S3Client.create();
        }

        byte[] data = new byte[sizeMB * 1024 * 1024];
        uploadFile(s3, bucket, "benchmark/upload-test.dat", data);

        return "uploaded " + sizeMB + " MB, cold start = " + coldStart;
    }

    static void uploadFile(S3Client s3, String bucket, String key, byte[] data) {
        PutObjectRequest request = PutObjectRequest.builder()
                .bucket(bucket)
                .key(key)
                .build();
        s3.putObject(request, RequestBody.fromBytes(data));
    }
}
