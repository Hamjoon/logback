package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import ch.qos.logback.core.util.ContextUtil;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link RollingFileAppender#getFile()}.
 */
public class RollingFileAppender_getFile_4_STest {

    @Test
    public void testGetFile() {
        // Arrange: create a RollingFileAppender and give it a context.
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        // ContextUtil#getContext() is an instance method in this version of Logback,
        // so we need to instantiate ContextUtil first.
        appender.setContext(new ContextUtil().getContext());

        // Act & Assert 1: before any file is set, getFile() should return null.
        assertNull("File should be null before it is set", appender.getFile());

        // Act: set a file name.
        String expectedFile = "target/test-output/rolling-test.log";
        appender.setFile(expectedFile);

        // Assert 2: getFile() must now return the exact string that was set.
        assertEquals("getFile() should return the file name that was set", expectedFile, appender.getFile());

        // Act: change the file name to another value.
        String anotherFile = "target/test-output/another.log";
        appender.setFile(anotherFile);

        // Assert 3: getFile() reflects the new value.
        assertEquals("getFile() should reflect the most recent file name", anotherFile, appender.getFile());

        // Additional sanity check using Hamcrest matcher.
        assertThat("File name should end with .log", appender.getFile(), Matchers.endsWith(".log"));
    }
}
