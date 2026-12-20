package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.layout.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSubject(String)}.
 */
public class SMTPAppenderBase_setSubject_12_STest {

    @Test
    public void testSetSubject() throws Exception {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> makeSubjectLayout() {
                // Not needed for this test
                return null;
            }

            @Override
            protected PatternLayout makeNewToPatternLayout(String pattern) {
                // Simple stub implementation
                PatternLayout pl = new PatternLayout();
                pl.setPattern(pattern);
                pl.start();
                return pl;
            }

            @Override
            protected PatternLayout makeNewFromPatternLayout(String pattern) {
                // Simple stub implementation
                PatternLayout pl = new PatternLayout();
                pl.setPattern(pattern);
                pl.start();
                return pl;
            }
        };

        // Helper to read the private 'subject' field via reflection
        Field subjectField = SMTPAppenderBase.class.getDeclaredField("subject");
        subjectField.setAccessible(true);

        // Initially the subject should be null
        assertNull(subjectField.get(appender));

        // Set a non‑null subject and verify the field is updated
        String firstSubject = "Test Subject 1";
        appender.setSubject(firstSubject);
        assertEquals(firstSubject, subjectField.get(appender));

        // Set another non‑null subject
        String secondSubject = "Another Subject";
        appender.setSubject(secondSubject);
        assertEquals(secondSubject, subjectField.get(appender));

        // Setting the subject to null should clear the field
        appender.setSubject(null);
        assertNull(subjectField.get(appender));
    }
}
