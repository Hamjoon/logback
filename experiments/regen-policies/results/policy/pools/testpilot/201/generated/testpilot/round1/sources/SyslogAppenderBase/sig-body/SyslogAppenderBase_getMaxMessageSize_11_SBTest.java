package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

public class SyslogAppenderBase_getMaxMessageSize_11_SBTest {

    /**
     * Verifies that {@link SyslogAppenderBase#getMaxMessageSize()} returns the
     * default value defined in {@link CoreConstants#DEFAULT_MAX_MESSAGE_SIZE}
     * and that the value can be changed via the corresponding setter.
     */
    @Test
    public void testGetMaxMessageSize() {
        // Create a concrete instance of the abstract SyslogAppenderBase using an anonymous subclass.
        SyslogAppenderBase<Object> appender = new SyslogAppenderBase<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op for testing purposes.
            }

            @Override
            public void start() {
                // No‑op for testing purposes.
            }
        };

        // By default the maxMessageSize should be CoreConstants.DEFAULT_MAX_MESSAGE_SIZE.
        int defaultSize = appender.getMaxMessageSize();
        assertEquals("Default maxMessageSize should match CoreConstants.DEFAULT_MAX_MESSAGE_SIZE",
                CoreConstants.DEFAULT_MAX_MESSAGE_SIZE, defaultSize);

        // Change the maxMessageSize using the public setter and verify the getter reflects the change.
        int newSize = 2048;
        appender.setMaxMessageSize(newSize);
        assertEquals("maxMessageSize should be updated after calling setMaxMessageSize",
                newSize, appender.getMaxMessageSize());
    }
}
