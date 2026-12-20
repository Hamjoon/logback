package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import java.lang.reflect.Method;
import static org.junit.Assert.*;

public class SaxEventRecorder_shouldIgnoreForElementPath_6_SBTest {

    @Test
    public void testShouldIgnoreForElementPath() throws Exception {
        // Create an instance of the class under test
        SaxEventRecorder recorder = new SaxEventRecorder();

        // Access the protected method via reflection
        Method shouldIgnoreMethod = SaxEventRecorder.class
                .getDeclaredMethod("shouldIgnoreForElementPath", String.class);
        shouldIgnoreMethod.setAccessible(true);

        // Tags that should be ignored according to Logback's implementation
        assertTrue("configuration tag must be ignored",
                (Boolean) shouldIgnoreMethod.invoke(recorder, CoreConstants.CONFIGURATION_TAG));
        assertTrue("included tag must be ignored",
                (Boolean) shouldIgnoreMethod.invoke(recorder, CoreConstants.INCLUDE_TAG));

        // Tags that must NOT be ignored
        assertFalse("appender tag must not be ignored",
                (Boolean) shouldIgnoreMethod.invoke(recorder, "appender"));
        assertFalse("logger tag must not be ignored",
                (Boolean) shouldIgnoreMethod.invoke(recorder, "logger"));
        assertFalse("any random tag must not be ignored",
                (Boolean) shouldIgnoreMethod.invoke(recorder, "randomTag"));
    }
}
