package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSubject(String)}.
 */
public class SMTPAppenderBase_setSubject_12_SBTest {

    @Test
    public void testSetSubject() throws Exception {
        // Create a real‑method mock of the abstract class so that we can invoke the concrete
        // setSubject method while leaving the rest of the class unimplemented.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Verify that a non‑null subject is stored correctly.
        String expected = "Test Subject";
        appender.setSubject(expected);

        Field subjectField = SMTPAppenderBase.class.getDeclaredField("subjectStr");
        subjectField.setAccessible(true);
        Object actual = subjectField.get(appender);
        assertEquals("The subjectStr field should contain the value passed to setSubject",
                expected, actual);

        // Verify that setting a null subject clears the field.
        appender.setSubject(null);
        Object cleared = subjectField.get(appender);
        assertNull("The subjectStr field should be null after setSubject(null)", cleared);
    }
}
