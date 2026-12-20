package ch.qos.logback.core.recovery;

import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.io.File;

public class ResilientFileOutputStream_toString_5_STest {

    @Test
    public void testToString() throws Exception {
        // Create a temporary file to back the ResilientFileOutputStream
        File tempFile = File.createTempFile("rfosTest", ".log");
        tempFile.deleteOnExit();

        // Initialise the stream (append = false, prudent = false)
        // The constructor expects a File instance, not a String path.
        try (ResilientFileOutputStream rfos = new ResilientFileOutputStream(
                tempFile, false, false)) {

            // Obtain the string representation
            String description = rfos.toString();

            // Verify that the description contains the class name and the file path
            assertThat(description, Matchers.allOf(
                    Matchers.startsWith("ResilientFileOutputStream"),
                    Matchers.containsString(tempFile.getAbsolutePath())
            ));
        }
    }
}
