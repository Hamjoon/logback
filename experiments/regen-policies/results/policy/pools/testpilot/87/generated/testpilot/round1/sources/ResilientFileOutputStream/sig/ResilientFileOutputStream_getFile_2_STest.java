package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;
import java.io.IOException;

public class ResilientFileOutputStream_getFile_2_STest {

    @Test
    public void testGetFile() throws IOException {
        // Create a temporary file name (the file itself does not need to exist yet)
        File tempFile = File.createTempFile("rfosTest", ".log");
        // Delete it so that ResilientFileOutputStream will create it on its own
        assertTrue("Failed to delete temporary file before test", tempFile.delete());

        ResilientFileOutputStream rfos = new ResilientFileOutputStream(tempFile);
        try {
            // The getFile() method should return the exact File instance supplied at construction
            assertThat(rfos.getFile(), Matchers.equalTo(tempFile));
        } finally {
            // Clean up resources and the file created by the stream
            rfos.close();
            if (tempFile.exists()) {
                assertTrue("Failed to delete temporary file after test", tempFile.delete());
            }
        }
    }
}
