package ch.qos.logback.core.rolling;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.rolling.helper.FileNamePattern;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.lang.reflect.Field;

/**
 * Tests for {@link RollingFileAppender#setFile(String)}.
 */
public class RollingFileAppender_setFile_3_STest {

    @Test
    public void testSetFile() throws Exception {
        // Arrange: create a fresh appender and give it a context (required by Logback components)
        RollingFileAppender<Object> appender = new RollingFileAppender<>();
        appender.setContext(new ContextBase());

        // Act: set the file name
        String expectedFile = "target/test-rolling-file.log";
        appender.setFile(expectedFile);

        // Assert 1: the public getter returns the same value
        assertEquals("The file name reported by getFile() should match the one set via setFile()", 
                     expectedFile, appender.getFile());

        // Assert 2: the internal FileNamePattern is also initialised with the same pattern
        Field fnpField = RollingFileAppender.class.getDeclaredField("fileNamePattern");
        fnpField.setAccessible(true);
        FileNamePattern fnp = (FileNamePattern) fnpField.get(appender);
        assertNotNull("fileNamePattern should be initialised after setFile()", fnp);
        assertThat("The pattern inside FileNamePattern should match the file name supplied",
                   fnp.getPattern(), Matchers.equalTo(expectedFile));
    }
}
