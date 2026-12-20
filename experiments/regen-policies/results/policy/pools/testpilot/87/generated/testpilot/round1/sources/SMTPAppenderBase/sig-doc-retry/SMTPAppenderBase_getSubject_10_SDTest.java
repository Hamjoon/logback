package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSubject_10_SDTest {

    @Test
    public void testGetSubject() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            // The abstract methods required by SMTPAppenderBase must be implemented.
            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                PatternLayout pl = new PatternLayout();
                pl.setPattern(pattern);
                return pl;
            }

            @Override
            protected PatternLayout makeNewSubjectPatternLayout(String pattern) {
                PatternLayout pl = new PatternLayout();
                pl.setPattern(pattern);
                return pl;
            }
        };

        // By default the subject should be null
        assertNull("Subject should be null before it is set", appender.getSubject());

        // Set a subject and verify that getSubject returns the same value
        String expectedSubject = "Test Subject";
        appender.setSubject(expectedSubject);
        assertEquals(
                "Subject returned by getSubject() should match the value set via setSubject()",
                expectedSubject,
                appender.getSubject()
        );
    }
}
