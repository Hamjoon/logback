package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#isSessionViaJNDI()}.
 */
public class SMTPAppenderBase_isSessionViaJNDI_43_STest {

    @Test
    public void testIsSessionViaJNDI() throws Exception {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase.
        // The only abstract method we have to implement is makeNewToPatternLayout(String).
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Return a simple PatternLayout that is correctly initialised.
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                layout.start();
                return layout;
            }
        };

        // Access the protected boolean field that backs isSessionViaJNDI()
        Field sessionViaJNDIField = SMTPAppenderBase.class.getDeclaredField("sessionViaJNDI");
        sessionViaJNDIField.setAccessible(true);

        // Scenario 1: sessionViaJNDI = true
        sessionViaJNDIField.setBoolean(appender, true);
        assertTrue("isSessionViaJNDI() should return true when the internal flag is true",
                appender.isSessionViaJNDI());

        // Scenario 2: sessionViaJNDI = false
        sessionViaJNDIField.setBoolean(appender, false);
        assertFalse("isSessionViaJNDI() should return false when the internal flag is false",
                appender.isSessionViaJNDI());
    }
}
