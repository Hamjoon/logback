package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class SaxEventRecorder_shouldIgnoreForElementPath_6_SBTest {

    @Test
    public void testShouldIgnoreForElementPath() throws Exception {
        // Arrange: create a recorder with a simple context
        Context context = new ContextBase();
        SaxEventRecorder recorder = new SaxEventRecorder(context);

        // Use reflection to access the protected method
        Method shouldIgnoreMethod = SaxEventRecorder.class
                .getDeclaredMethod("shouldIgnoreForElementPath", String.class);
        shouldIgnoreMethod.setAccessible(true);

        // Act & Assert: known ignored tag (as defined in CoreConstants.XML_PARSING_IGNORE_TAGS)
        boolean ignored = (Boolean) shouldIgnoreMethod.invoke(recorder, "configuration");
        assertTrue("The tag 'configuration' should be ignored", ignored);

        // Act & Assert: a normal tag should not be ignored
        boolean notIgnored = (Boolean) shouldIgnoreMethod.invoke(recorder, "appender");
        assertFalse("The tag 'appender' should not be ignored", notIgnored);
    }
}
