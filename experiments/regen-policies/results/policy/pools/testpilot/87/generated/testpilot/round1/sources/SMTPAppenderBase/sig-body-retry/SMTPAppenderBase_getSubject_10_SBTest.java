package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import static org.junit.Assert.*;

public class SMTPAppenderBase_getSubject_10_SBTest {

    @Test
    public void testGetSubject() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for this test
            }

            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // no‑op for this test
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Provide a simple, non‑null PatternLayout implementation required by the abstract class.
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                // The context is required for proper initialization; the base class supplies it.
                layout.setContext(getContext());
                layout.start();
                return layout;
            }
        };

        // 1. By default the subject should be null
        assertNull("Subject should be null before it is set", appender.getSubject());

        // 2. After setting a subject, getSubject should return the same value
        String expectedSubject = "Test Subject";
        appender.setSubject(expectedSubject);
        assertEquals("Subject should match the value set via setSubject()", expectedSubject, appender.getSubject());
    }
}
