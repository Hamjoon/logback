package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class SyslogAppenderBase_setMaxMessageSize_12_SBTest {

    @Test
    public void testSetMaxMessageSize() throws Exception {
        // Create a real‑method mock of the abstract class so that concrete methods (like setMaxMessageSize)
        // are executed while abstract methods are left as no‑ops.
        SyslogAppenderBase<Object> appender = Mockito.mock(SyslogAppenderBase.class, CALLS_REAL_METHODS);

        // Default value (as defined in Logback) is 1024; we change it to a different value.
        int newSize = 2048;
        appender.setMaxMessageSize(newSize);

        // Use reflection to read the private/protected field 'maxMessageSize' and verify it was updated.
        Field field = SyslogAppenderBase.class.getDeclaredField("maxMessageSize");
        field.setAccessible(true);
        int actualSize = (int) field.get(appender);

        assertEquals("maxMessageSize should be updated by setMaxMessageSize()", newSize, actualSize);
    }
}
