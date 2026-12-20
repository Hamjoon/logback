package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSubject(String)}.
 */
public class SMTPAppenderBase_setSubject_12_SDTest {

    @Test
    public void testSetSubject() throws Exception {
        // Create a real‑method mock of the abstract class so that we can invoke the concrete
        // setSubject method while leaving abstract methods unimplemented.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Access the private 'subject' field via reflection.
        Field subjectField = SMTPAppenderBase.class.getDeclaredField("subject");
        subjectField.setAccessible(true);

        // 1. Normal non‑null value
        String testSubject = "Test Subject";
        appender.setSubject(testSubject);
        assertEquals("Subject should be set to the provided string",
                testSubject, subjectField.get(appender));

        // 2. Null value – the field should become null
        appender.setSubject(null);
        assertNull("Subject should be null after setting null", subjectField.get(appender));
    }
}
