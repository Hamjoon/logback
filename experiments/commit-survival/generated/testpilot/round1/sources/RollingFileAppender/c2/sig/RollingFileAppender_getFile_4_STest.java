package ch.qos.logback.core.rolling;

import ch.qos.logback.core.rolling.RollingFileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class RollingFileAppender_getFile_4_STest {

    @Test
    public void testGetFile() {
        // Arrange: create a RollingFileAppender and configure a file name
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        String expectedFile = "target/test-output/rolling-file-appender.log";

        // Act: set the file and retrieve it via getFile()
        appender.setFile(expectedFile);
        String actualFile = appender.getFile();

        // Assert: the returned file name matches the one we set
        assertEquals("RollingFileAppender#getFile() should return the file name that was set",
                     expectedFile, actualFile);
    }
}
