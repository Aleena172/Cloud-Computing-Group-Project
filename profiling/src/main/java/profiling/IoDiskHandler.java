package profiling;

import com.amazonaws.services.lambda.runtime.Context;
import com.amazonaws.services.lambda.runtime.RequestHandler;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.Map;

public class IoDiskHandler implements RequestHandler<Map<String, Object>, String> {

    // used to check if this is a cold start
    static boolean isFirstCall = true;

    public String handleRequest(Map<String, Object> input, Context context) {

        boolean coldStart = false;
        if (isFirstCall) {
            coldStart = true;
            isFirstCall = false;
        }

        // size of the file to write and read, in MB
        int sizeMB = 50;
        if (input != null && input.get("sizeMB") != null) {
            sizeMB = Integer.parseInt(input.get("sizeMB").toString());
        }


        File file = new File("/tmp/benchmark-file.dat");

        writeFile(file, sizeMB);
        long bytesRead = readFile(file);
        file.delete();

        return "wrote and read " + (bytesRead / (1024 * 1024)) + " MB, cold start = " + coldStart;
    }

    // writes the file 1 MB at a time
    static void writeFile(File file, int sizeMB) {
        byte[] block = new byte[1024 * 1024];
        try {
            FileOutputStream out = new FileOutputStream(file);
            for (int i = 0; i < sizeMB; i++) {
                out.write(block);
            }
            out.getFD().sync();
            out.close();
        } catch (IOException e) {
            throw new RuntimeException("Could not write file", e);
        }
    }

    // reads the whole file and returns how many bytes were read
    static long readFile(File file) {
        byte[] buffer = new byte[1024 * 1024];
        long total = 0;
        try {
            FileInputStream in = new FileInputStream(file);
            int count = in.read(buffer);
            while (count != -1) {
                total = total + count;
                count = in.read(buffer);
            }
            in.close();
        } catch (IOException e) {
            throw new RuntimeException("Could not read file", e);
        }
        return total;
    }
}