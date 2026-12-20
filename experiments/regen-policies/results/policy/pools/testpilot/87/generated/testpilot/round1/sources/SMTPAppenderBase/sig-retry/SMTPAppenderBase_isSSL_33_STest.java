package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.layout.PatternLayout;

/**
 * Test for the {@code isSSL()} / {@code setSSL(boolean)} methods of
 * {@link SMTPAppenderBase}.  The abstract class requires an implementation of
 * {@code makeNewToPatternLayout(String)}; a minimal concrete subclass is
 * provided inside the test.
 */
public class SMTPAppenderBase_isSSL_33_STest {

    @Test
    public void testIsSSL() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected String getSubject(Object eventObject) {
                // Not needed for this test
                return null;
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Simple, functional implementation – the layout is never used
                // in this test, but we must satisfy the abstract contract.
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                layout.setContext(getContext());
                layout.start();
                return layout;
            }
        };

        // By default the SSL flag should be false
        assertFalse("SSL should be disabled by default", appender.isSSL());

        // Enable SSL and verify the flag changes
        appender.setSSL(true);
        assertTrue("SSL should be enabled after setSSL(true)", appender.isSSL());

        // Disable SSL again and verify
        appender.setSSL(false);
        assertFalse("SSL should be disabled after setSSL(false)", appender.isSSL());
    }
}
