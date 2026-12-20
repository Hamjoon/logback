package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import org.junit.Test;
import static org.junit.Assert.*;

public class FileAppender_rawFileProperty_3_SDTest {

    @Test
    public void testRawFileProperty() {
        // Case 1: file property is set
        FileAppender<Object> appenderWithFile = new FileAppender<>();
        String expectedPath = "test-output.log";
        appenderWithFile.setFile(expectedPath);
        assertEquals("rawFileProperty should return the value set via setFile()", 
                     expectedPath, appenderWithFile.rawFileProperty());

        // Case 2: file property is not set (null)
        FileAppender<Object> appenderWithoutFile = new FileAppender<>();
        assertNull("rawFileProperty should return null when no file is configured", 
                   appenderWithoutFile.rawFileProperty());
    }
}
