package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.io.File;
import java.io.IOException;

/**
 * Tests for {@link ResilientFileOutputStream#getDescription()}.
 */
public class ResilientFileOutputStream_getDescription_3_STest {

    @Test
    public void testGetDescription() throws IOException {
        // create a temporary file that will be used by the ResilientFileOutputStream
        File tempFile = File.createTempFile("rfos-test", ".log");
        tempFile.deleteOnExit();

        // instantiate the class under test – the constructor used by Logback takes
        // (File file, boolean append, long bufferSize)
        // a buffer size of 0 disables buffering, which is fine for this test
        ResilientFileOutputStream rfos = new ResilientFileOutputStream(
                tempFile,
                /*append=*/ true,
                /*bufferSize=*/ 0L
        );

        // obtain the description
        String description = rfos.getDescription();

        // basic sanity checks
        assertNotNull("Description must not be null", description);
        assertTrue("Description should start with the class name",
                description.startsWith("ResilientFileOutputStream"));
        // the description should contain the absolute path of the underlying file
        assertThat("Description must contain the file's absolute path",
                description, Matchers.containsString(tempFile.getAbsolutePath()));

        // clean up
        rfos.close();
    }
}
