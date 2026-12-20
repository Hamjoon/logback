package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.pattern.PatternLayout;

/**
 * Fixed test for {@link SMTPAppenderBase#getSubject()}.
 * The anonymous subclass now implements the required abstract method
 * {@code makeNewToPatternLayout(String)}.
 */
public class SMTPAppenderBase_getSubject_10_SBTest {

    @Test
    public void testGetSubject() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing purposes
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Simple stub implementation sufficient for the test
                PatternLayout layout = new PatternLayout();
                layout.setPattern(pattern);
                // Ensure the layout has a context; the base class provides getContext()
                layout.setContext(getContext());
                layout.start();
                return layout;
            }
        };

        // 1. By default the subject should be null
        assertNull("Subject should be null before it is set", appender.getSubject());

        // 2. After setting a subject, getSubject must return the same value
        String firstSubject = "Test Subject";
        appender.setSubject(firstSubject);
        assertEquals("Subject should match the value that was set", firstSubject, appender.getSubject());

        // 3. Changing the subject should be reflected by getSubject as well
        String secondSubject = "Another Subject";
        appender.setSubject(secondSubject);
        assertEquals("Subject should reflect the most recent value set", secondSubject, appender.getSubject());
    }
}
