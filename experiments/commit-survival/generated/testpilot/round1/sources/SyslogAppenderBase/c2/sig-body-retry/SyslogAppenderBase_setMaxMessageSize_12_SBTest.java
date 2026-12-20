package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SyslogAppenderBase#setMaxMessageSize(int)}.
 */
public class SyslogAppenderBase_setMaxMessageSize_12_SBTest {

    /**
     * Verify that {@code setMaxMessageSize} stores the supplied value in the
     * {@code maxMessageSize} field. The field is private, so we access it via
     * reflection.
     */
    @Test
    public void testSetMaxMessageSize() throws Exception {
        // Create a minimal concrete subclass of the abstract SyslogAppenderBase
        class DummyAppender extends SyslogAppenderBase<Object> {
            @Override
            public String getRemoteHost() { return "localhost"; }

            @Override
            public int getPort() { return 514; }

            @Override
            public String getProtocol() { return "UDP"; }

            @Override
            public String getFacility() { return "LOCAL0"; }

            @Override
            public Layout<Object> getLayout() { return null; }

            @Override
            public int getSeverityForEvent(Object event) { return 0; }

            @Override
            public void start() {}

            @Override
            public void stop() {}
        }

        DummyAppender appender = new DummyAppender();

        // Set a specific max message size
        int expectedSize = 4096;
        appender.setMaxMessageSize(expectedSize);

        // Use reflection to read the private field 'maxMessageSize'
        Field field = SyslogAppenderBase.class.getDeclaredField("maxMessageSize");
        field.setAccessible(true);
        int actualSize = (int) field.get(appender);

        // Verify that the field was updated correctly
        assertEquals("maxMessageSize should be set to the value passed to setMaxMessageSize",
                     expectedSize, actualSize);
    }
}
