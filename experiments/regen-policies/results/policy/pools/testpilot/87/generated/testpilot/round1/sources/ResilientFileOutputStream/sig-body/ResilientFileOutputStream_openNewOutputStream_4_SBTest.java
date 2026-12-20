package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;

public class ResilientFileOutputStream_openNewOutputStream_4_SBTest {

    @Test
    public void testOpenNewOutputStream() throws Exception {
        // create a temporary file
        Path tempPath = Files.createTempFile("rfos-test-", ".log");
        File tempFile = tempPath.toFile();
        tempFile.deleteOnExit();

        // instantiate ResilientFileOutputStream (uses the no‑arg constructor)
        ResilientFileOutputStream rfos = ResilientFileOutputStream.class.getDeclaredConstructor().newInstance();

        // inject the temporary file into the private 'file' field
        Field fileField = ResilientFileOutputStream.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(rfos, tempFile);

        // invoke the method under test
        Method openMethod = ResilientFileOutputStream.class.getDeclaredMethod("openNewOutputStream");
        openMethod.setAccessible(true);
        OutputStream os = (OutputStream) openMethod.invoke(rfos);

        // verify that a BufferedOutputStream is returned
        assertEquals("Returned stream should be a BufferedOutputStream",
                java.io.BufferedOutputStream.class, os.getClass());

        // write some data and close the stream
        String payload = "Logback test line\n";
        os.write(payload.getBytes("UTF-8"));
        os.flush();
        os.close();

        // read back the file content and verify it matches what we wrote
        byte[] fileBytes = Files.readAllBytes(tempPath);
        String fileContent = new String(fileBytes, "UTF-8");
        assertEquals("File content should match the payload written through the stream",
                payload, fileContent);
    }
}
