package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSessionViaJNDI(boolean)}.
 */
public class SMTPAppenderBase_setSessionViaJNDI_44_SBDTest {

    @Test
    public void testSetSessionViaJNDI() throws Exception {
        // Create a real‑method mock of the abstract class so that concrete methods
        // (including setSessionViaJNDI) are executed while abstract ones are stubbed.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // Initially the flag should be false (default value).
        assertFalse("sessionViaJNDI should be false by default", getSessionViaJNDI(appender));

        // Set to true and verify the internal field changed.
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setting true", getSessionViaJNDI(appender));

        // Set back to false and verify again.
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after setting false", getSessionViaJNDI(appender));
    }

    /**
     * Uses reflection to read the private {@code sessionViaJNDI} field from
     * {@link SMTPAppenderBase}.
     */
    private static boolean getSessionViaJNDI(SMTPAppenderBase<?> appender) throws Exception {
        Field field = SMTPAppenderBase.class.getDeclaredField("sessionViaJNDI");
        field.setAccessible(true);
        return field.getBoolean(appender);
    }
}
