package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_getSubject_10_SBDTest {

    @Test
    public void testGetSubject() {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> makeSubjectLayout() {
                // Not needed for this test
                return null;
            }

            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                // Not needed for this test
                return null;
            }
        };

        // Before any configuration the subject should be null
        assertNull("Subject should be null before it is set", appender.getSubject());

        // Set a subject and verify that getSubject returns the same value
        String expectedSubject = "Test Subject";
        appender.setSubject(expectedSubject);
        assertEquals(
                "Subject returned by getSubject() should match the value set via setSubject()",
                expectedSubject,
                appender.getSubject()
        );

        // Change the subject to another value and verify again
        String anotherSubject = "Another Subject";
        appender.setSubject(anotherSubject);
        assertEquals(
                "Subject should reflect the most recent value set",
                anotherSubject,
                appender.getSubject()
        );
    }
}
