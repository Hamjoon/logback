package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setMaxMessageSize(int)}.
 */
public class SyslogAppenderBase_setMaxMessageSize_12_SBDTest {

    @Test
    public void testSetMaxMessageSize() throws Exception {
        // Create a real‑method mock of the abstract SyslogAppenderBase.
        // CALLS_REAL_METHODS makes concrete methods (like setMaxMessageSize) execute,
        // while abstract methods are left as no‑ops.
        @SuppressWarnings("unchecked")
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Verify the default (or initial) value via reflection – we only need the field to exist.
        Field field = SyslogAppenderBase.class.getDeclaredField("maxMessageSize");
        field.setAccessible(true);
        int originalValue = (int) field.get(appender);

        // Choose a distinct test value.
        int testValue = 12345;
        assertNotEquals("Test value must differ from the original default", originalValue, testValue);

        // Invoke the method under test.
        appender.setMaxMessageSize(testValue);

        // Read back the field value and assert it was updated.
        int updatedValue = (int) field.get(appender);
        assertEquals("maxMessageSize should be updated by setMaxMessageSize", testValue, updatedValue);
    }
}
