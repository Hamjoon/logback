package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.*;
import java.nio.file.*;
import java.lang.reflect.Field;

public class ResilientFileOutputStream_openNewOutputStream_4_SBTest {

    @Test
    public void testOpenNewOutputStream() throws Exception {
        // create a temporary file that will be used by the ResilientFileOutputStream
        Path tempPath = Files.createTempFile("rfos-test-", ".log");
        File tempFile = tempPath.toFile();
        // ensure the file is deleted on JVM exit (in case the test fails before cleanup)
        tempFile.deleteOnExit();

        // instantiate the class under test
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile);

        // invoke the method under test (package‑private, accessible because we are in the same package)
        OutputStream os = rfos.openNewOutputStream();

        // 1. Verify that the returned stream is a BufferedOutputStream
        assertTrue("Returned stream should be a BufferedOutputStream",
                os instanceof BufferedOutputStream);

        // 2. Verify that the private field 'fos' has been set to a FileOutputStream
        Field fosField = ResilientFileOutputStream.class.getDeclaredField("fos");
        fosField.setAccessible(true);
        Object fosObj = fosField.get(rfos);
        assertNotNull("Internal FileOutputStream (fos) should not be null", fosObj);
        assertTrue("Internal fos should be a FileOutputStream", fosObj instanceof FileOutputStream);

        // 3. Write some data through the returned stream, close it and verify the file content
        String testData = "HelloResilientFileOutputStream";
        os.write(testData.getBytes("UTF-8"));
        os.close(); // this also closes the underlying FileOutputStream

        // read back the file content
        byte[] fileBytes = Files.readAllBytes(tempPath);
        String fileContent = new String(fileBytes, "UTF-8");
        assertEquals("File content should match the data written via openNewOutputStream",
                testData, fileContent);

        // cleanup
        Files.deleteIfExists(tempPath);
    }
}
