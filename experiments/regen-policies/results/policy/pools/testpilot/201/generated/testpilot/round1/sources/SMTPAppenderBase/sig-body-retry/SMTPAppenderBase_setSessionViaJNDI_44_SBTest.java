package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSessionViaJNDI(boolean)}.
 */
public class SMTPAppenderBase_setSessionViaJNDI_44_SBTest {

    @Test
    public void testSetSessionViaJNDI() throws Exception {
        // Create a minimal concrete instance of the (potentially abstract) SMTPAppenderBase.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            // The abstract methods required by SMTPAppenderBase are not needed for this test,
            // so we provide trivial implementations that return null.
            @Override
            protected PatternLayoutBase<Object> makeSubjectLayout(String pattern) {
                return null;
            }

            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
                return null;
            }
        };

        // Access the private field that stores the flag via reflection.
        Field sessionViaJNDIField = SMTPAppenderBase.class.getDeclaredField("sessionViaJNDI");
        sessionViaJNDIField.setAccessible(true);

        // Verify default value (should be false as per Logback's implementation).
        assertFalse("Default sessionViaJNDI should be false",
                (Boolean) sessionViaJNDIField.get(appender));

        // Set to true and verify.
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setting true",
                (Boolean) sessionViaJNDIField.get(appender));

        // Set back to false and verify.
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after setting false",
                (Boolean) sessionViaJNDIField.get(appender));
    }
}
