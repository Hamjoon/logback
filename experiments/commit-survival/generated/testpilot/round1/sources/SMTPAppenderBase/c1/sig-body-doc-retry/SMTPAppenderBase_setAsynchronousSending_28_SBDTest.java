package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setAsynchronousSending_28_SBDTest {

    /**
     * Verify that {@link SMTPAppenderBase#setAsynchronousSending(boolean)} correctly
     * updates the internal {@code asynchronousSending} flag. The test uses a minimal
     * concrete subclass of the abstract {@code SMTPAppenderBase} to exercise the
     * setter and the corresponding getter {@code isAsynchronousSending()}.
     */
    @Test
    public void testSetAsynchronousSending() {
        // Create a minimal concrete instance of the abstract class.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> makeLayout() {
                // No layout needed for this test.
                return null;
            }

            @Override
            protected Layout<Object> makeSubjectLayout() {
                // No subject layout needed for this test.
                return null;
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Simple implementation sufficient for the test.
                PatternLayout pl = new PatternLayout();
                pl.setPattern(pattern);
                pl.start();
                return pl;
            }
        };

        // By default Logback's SMTPAppenderBase uses asynchronous sending.
        assertTrue("Default should be asynchronous", appender.isAsynchronousSending());

        // Switch to synchronous sending and verify the change.
        appender.setAsynchronousSending(false);
        assertFalse("After setting to false, should be synchronous", appender.isAsynchronousSending());

        // Switch back to asynchronous sending and verify again.
        appender.setAsynchronousSending(true);
        assertTrue("After setting to true, should be asynchronous again", appender.isAsynchronousSending());
    }
}
