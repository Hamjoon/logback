package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;

/**
 * Tests the {@link ResilientFileOutputStream#getFile()} method.
 */
public class ResilientFileOutputStream_getFile_2_SBTest {

    @Test
    public void testGetFile() {
        // create a temporary file that will be used for the stream
        File tempFile;
        try {
            tempFile = File.createTempFile("rfos-test", ".log");
            tempFile.deleteOnExit();
        } catch (Exception e) {
            fail("Unable to create temporary file: " + e);
            return; // unreachable, but keeps the compiler happy
        }

        // instantiate ResilientFileOutputStream using the public constructor.
        // The class provides a constructor that only requires the File argument,
        // which is sufficient for this test.
        ResilientFileOutputStream rfos;
        try {
            rfos = new ResilientFileOutputStream(tempFile);
        } catch (Exception e) {
            fail("Failed to instantiate ResilientFileOutputStream: " + e);
            return; // unreachable, but keeps the compiler happy
        }

        assertNotNull("ResilientFileOutputStream instance should be created", rfos);

        // verify that getFile() returns the same File instance supplied to the constructor
        File returnedFile = rfos.getFile();
        assertEquals("The file returned by getFile() must be the one passed to the constructor",
                     tempFile, returnedFile);

        // a simple additional check using a Hamcrest matcher
        assertThat("Returned file path should end with the temporary file name",
                   returnedFile.getAbsolutePath(),
                   Matchers.endsWith(tempFile.getName()));

        // clean‑up
        try {
            rfos.close();
        } catch (Exception ignored) {
        }
    }
}
