package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#setSubject(String)}.
 */
public class SMTPAppenderBase_setSubject_12_SBDTest {

    @Test
    public void testSetSubject() throws Exception {
        // Create a mock that calls real methods for concrete implementations.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = Mockito.mock(SMTPAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // First, set a non‑null subject and verify the internal field.
        String subject = "Test Subject";
        appender.setSubject(subject);

        Field subjectField = SMTPAppenderBase.class.getDeclaredField("subjectStr");
        subjectField.setAccessible(true);
        assertEquals("The subjectStr field should contain the value passed to setSubject",
                     subject, subjectField.get(appender));

        // Then, set a null subject and verify the field becomes null.
        appender.setSubject(null);
        assertNull("The subjectStr field should be null after setting a null subject",
                   subjectField.get(appender));
    }
}
