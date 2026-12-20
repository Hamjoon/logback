package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.OutputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link ResilientFileOutputStream#openNewOutputStream()}.
 * The test covers a successful creation of an output stream and a failure
 * scenario where the target path is a directory (which should result in an {@link IOException}).
 */
public class ResilientFileOutputStream_openNewOutputStream_4_STest {

    @Test
    public void testOpenNewOutputStream() throws Exception {
        // ----- SUCCESS CASE -------------------------------------------------
        // Create a temporary directory for the test files
        Path tempDir = Files.createTempDirectory("rfos_test_success");
        File outFile = new File(tempDir.toFile(), "test.log");

        // Initialise the ResilientFileOutputStream (append=false, bufferSize=0L)
        // The constructor signature is (File file, boolean append, long bufferSize)
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(outFile, false, 0L);

        // Open a new output stream and verify it is not null
        OutputStream os = rfos.openNewOutputStream();
        assertNotNull("The opened OutputStream should not be null", os);

        // Write some data and close the stream
        String payload = "hello logback";
        os.write(payload.getBytes(StandardCharsets.UTF_8));
        os.close();

        // Verify that the file was created and contains the expected data
        assertTrue("The output file should exist after writing", outFile.exists());
        String fileContent = new String(Files.readAllBytes(outFile.toPath()), StandardCharsets.UTF_8);
        assertEquals("File content should match the written payload", payload, fileContent);

        // Clean up the success case files
        Files.deleteIfExists(outFile.toPath());
        Files.deleteIfExists(tempDir);

        // ----- FAILURE CASE --------------------------------------------------
        // Use a directory as the target file – this should cause an IOException
        Path failureDir = Files.createTempDirectory("rfos_test_failure");
        File dirAsFile = failureDir.toFile(); // a directory, not a regular file

        ResilientFileOutputStream rfosFailure = new ResilientFileOutputStream(dirAsFile, false, 0L);
        try {
            rfosFailure.openNewOutputStream();
            fail("Expected IOException when attempting to open a directory as a file");
        } catch (IOException e) {
            // Expected path – the message should indicate the problem with the directory
            assertThat(e.getMessage(), Matchers.containsString("Is a directory"));
        } finally {
            // Clean up the failure case directory
            Files.deleteIfExists(failureDir);
        }
    }
}
