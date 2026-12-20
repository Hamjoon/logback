package ch.qos.logback.core.net;

import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSubject_12_SBTest {

    // Minimal concrete subclass of SMTPAppenderBase to expose the abstract method.
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void sendBuffer(CyclicBuffer<Object> cb) {
            // No‑op for testing purposes.
        }

        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout pl = new PatternLayout();
            pl.setPattern(pattern);
            // The context is required for PatternLayout; use the one from the appender.
            pl.setContext(getContext());
            pl.start();
            return pl;
        }
    }

    @Test
    public void testSetSubject() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify normal string assignment.
        String expected = "Test Subject";
        appender.setSubject(expected);
        assertEquals("Subject should be set to the provided value",
                expected, appender.getSubject());

        // Verify that setting null clears the subject.
        appender.setSubject(null);
        assertNull("Subject should be null after setting null",
                appender.getSubject());
    }
}
