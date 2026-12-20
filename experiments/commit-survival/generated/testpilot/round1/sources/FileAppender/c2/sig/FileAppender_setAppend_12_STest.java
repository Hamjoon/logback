package ch.qos.logback.core;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.recovery.ResilientFileOutputStream;
import ch.qos.logback.core.util.ContextUtil;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.FileUtil;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.File;
import java.lang.reflect.Field;

/**
 * Tests for {@link FileAppender#setAppend(boolean)}.
 */
public class FileAppender_setAppend_12_STest {

    @Test
    public void testSetAppend() throws Exception {
        // Create a FileAppender instance (raw type is sufficient for the test)
        FileAppender<Object> appender = new FileAppender<>();

        // Give it a dummy context – required for start/stop life‑cycle methods
        appender.setContext(new ContextBase());

        // By default the appender should append (the default value in Logback is true)
        assertTrue("Default append flag should be true", appender.isAppend());

        // Change the flag to false and verify via the public getter
        appender.setAppend(false);
        assertFalse("Append flag should be false after setAppend(false)", appender.isAppend());

        // Verify that the private field 'append' really holds the new value
        Field appendField = FileAppender.class.getDeclaredField("append");
        appendField.setAccessible(true);
        boolean fieldValue = (Boolean) appendField.get(appender);
        assertFalse("Private field 'append' should be false after setAppend(false)", fieldValue);

        // Switch back to true and repeat the checks
        appender.setAppend(true);
        assertTrue("Append flag should be true after setAppend(true)", appender.isAppend());

        fieldValue = (Boolean) appendField.get(appender);
        assertTrue("Private field 'append' should be true after setAppend(true)", fieldValue);
    }
}
