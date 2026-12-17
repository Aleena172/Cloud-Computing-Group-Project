package profiling;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import java.util.Map;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public class CpuKeygenHandler implements RequestHandler<Map<String, Object>, String> {

    // used to check if this is a cold start
    static boolean isFirstCall = true;

    public String handleRequest(Map<String, Object> input, Context context) {

        boolean coldStart = false;
        if (isFirstCall) {
            coldStart = true;
            isFirstCall = false;
        }

        // how many times the hash is repeated to make the key
        int iterations = 50000;
        if (input != null && input.get("iterations") != null) {
            iterations = Integer.parseInt(input.get("iterations").toString());
        }

        byte[] key = makeSecretKey("my-test-password", iterations);

        return "key length = " + key.length + " bytes, cold start = " + coldStart;
    }


    static byte[] makeSecretKey(String password, int iterations) {
        try {
            byte[] salt = "fixed-salt".getBytes();
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, iterations, 256);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            return factory.generateSecret(spec).getEncoded();
        } catch (Exception e) {
            throw new RuntimeException("Could not create key", e);
        }
    }
}