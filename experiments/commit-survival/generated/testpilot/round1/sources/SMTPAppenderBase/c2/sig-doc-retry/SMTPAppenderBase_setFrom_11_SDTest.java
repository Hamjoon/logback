package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Test for {@link SMTPAppenderBase#setFrom(String)}.
 */
public class SMTPAppenderBase_setFrom_11_SDTest {

    /**
     * Retrieves the value of the private {@code from} field from the given appender
     * using reflection.
     */
    private static String getFromField(SMTPAppenderBase<?> appender) {
        try {
            Field f = SMTPAppenderBase.class.getDeclaredField("from");
            f.setAccessible(true);
            return (String) f.get(appender);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testSetFrom() {
        // Create a real‑method mock of the abstract class so that we can invoke the concrete
        // setFrom implementation while leaving abstract methods unimplemented.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Initially the 'from' field should be null.
        assertNull("Initial from value must be null", getFromField(appender));

        // Set a valid e‑mail address and verify the field is updated.
        String address = "sender@example.com";
        appender.setFrom(address);
        assertEquals("From field should be set to the supplied address", address, getFromField(appender));

        // Setting the value to null should clear the field.
        appender.setFrom(null);
        assertNull("From field should be null after setting null", getFromField(appender));
    }
}
