package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.SMTPAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.Map;

/**
 * Tests for {@link SMTPAppenderBase#isSessionViaJNDI()}.
 */
public class SMTPAppenderBase_isSessionViaJNDI_43_SBTest {

    @Test
    public void testIsSessionViaJNDI() throws Exception {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op – we only need the instance for the getter test
            }

            @Override
            protected PatternLayoutBase<Object> makeNewToPatternLayout(String pattern) {
                // Return a very simple PatternLayoutBase implementation.
                return new PatternLayoutBase<Object>() {
                    @Override
                    protected Map<String, String> getDefaultConverterMap() {
                        // An empty map is sufficient for the test.
                        return new HashMap<>();
                    }
                };
            }
        };

        // By default the flag should be false
        assertFalse("sessionViaJNDI should be false by default", appender.isSessionViaJNDI());

        // Use reflection to flip the private field to true
        Field sessionViaJNDIField = SMTPAppenderBase.class.getDeclaredField("sessionViaJNDI");
        sessionViaJNDIField.setAccessible(true);
        sessionViaJNDIField.set(appender, true);

        // Now the getter must reflect the updated value
        assertTrue("sessionViaJNDI should be true after reflective update", appender.isSessionViaJNDI());
    }
}
