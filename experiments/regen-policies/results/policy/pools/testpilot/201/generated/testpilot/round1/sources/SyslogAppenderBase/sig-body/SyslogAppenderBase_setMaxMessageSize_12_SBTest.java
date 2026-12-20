package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setMaxMessageSize(int)}.
 */
public class SyslogAppenderBase_setMaxMessageSize_12_SBTest {

    @Test
    public void testSetMaxMessageSize() throws Exception {
        // Create a real‑method mock of the abstract class so that we can invoke the concrete method.
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, Mockito.CALLS_REAL_METHODS);

        // Verify the default (implementation‑specific) value is not the test value.
        // This also ensures the field exists.
        Field maxSizeField = SyslogAppenderBase.class.getDeclaredField("maxMessageSize");
        maxSizeField.setAccessible(true);
        int defaultValue = (int) maxSizeField.get(appender);
        assertNotEquals("Pre‑condition: default maxMessageSize should differ from test value", 1234, defaultValue);

        // Set a new max message size.
        appender.setMaxMessageSize(1234);

        // Retrieve the field value via reflection and assert it was updated.
        int actualValue = (int) maxSizeField.get(appender);
        assertEquals("setMaxMessageSize should store the supplied value", 1234, actualValue);
    }
}
