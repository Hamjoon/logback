package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.RollingFileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Test for {@link RollingFileAppender#setFile(String)}.
 */
public class RollingFileAppender_setFile_3_STest {

    @Test
    public void testSetFile() throws Exception {
        // Create a temporary file name (the file itself does not need to exist for setFile)
        Path tempFile = Files.createTempFile("rollingFileAppenderTest", ".log");
        String firstPath = tempFile.toAbsolutePath().toString();

        // Instantiate the appender and give it a minimal context
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(new ContextBase());

        // First call to setFile
        appender.setFile(firstPath);
        assertEquals("The file name should be stored after the first setFile call", firstPath, appender.getFile());

        // Change the file name and verify that the internal state is updated
        String secondPath = firstPath + ".new";
        appender.setFile(secondPath);
        assertEquals("The file name should be updated after a second setFile call", secondPath, appender.getFile());

        // Clean up the temporary file created for the test
        Files.deleteIfExists(tempFile);
    }
}
