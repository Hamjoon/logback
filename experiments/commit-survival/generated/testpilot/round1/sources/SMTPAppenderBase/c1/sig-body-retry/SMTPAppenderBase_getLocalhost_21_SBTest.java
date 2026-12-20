package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.Layout;

/**
 * Test for {@link SMTPAppenderBase#getLocalhost()}.
 *
 * The original test failed because {@link SMTPAppenderBase} is abstract and
 * requires an implementation of {@code makeNewToPatternLayout(String)}.
 * The anonymous subclass now provides a minimal stub implementation.
 */
public class SMTPAppenderBase_getLocalhost_21_SBTest {

    @Test
    public void testGetLocalhost() {
        // Create a concrete instance of the abstract SMTPAppenderBase using an anonymous subclass
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            public void start() {
                // no‑op for testing
            }

            @Override
            public void stop() {
                // no‑op for testing
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // Minimal stub – the layout is not needed for this test
                return null;
            }
        };

        // By default the localhost property should be null
        assertNull("Default localhost should be null", appender.getLocalhost());

        // Set a custom localhost value and verify the getter returns it
        String expectedHost = "my.test.host";
        appender.setLocalhost(expectedHost);
        assertEquals("Getter should return the value set via setter", expectedHost, appender.getLocalhost());
    }
}
