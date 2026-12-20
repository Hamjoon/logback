package ch.qos.logback.core.net;

import ch.qos.logback.core.net.SMTPAppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#getSubject()}.
 */
public class SMTPAppenderBase_getSubject_10_SDTest {

    @Test
    public void testGetSubject() {
        // Create a real‑method mock of the abstract class so that we can use its
        // concrete setter/getter without needing a concrete subclass.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Verify default value is null.
        assertNull("Subject should be null before it is set", appender.getSubject());

        // Set a subject and verify that the getter returns the same value.
        String expectedSubject = "Test email subject";
        appender.setSubject(expectedSubject);
        assertEquals("Getter should return the value set via setSubject()", expectedSubject,
                appender.getSubject());

        // Change the subject to another value and verify again.
        String anotherSubject = "Another subject line";
        appender.setSubject(anotherSubject);
        assertEquals("Getter should reflect the most recent value set", anotherSubject,
                appender.getSubject());
    }
}
