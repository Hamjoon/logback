package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.net.InetAddress;

/**
 * Tests for {@link AbstractSocketAppender#setReconnectionDelay(Duration)}.
 */
public class AbstractSocketAppender_setReconnectionDelay_11_STest {

    @Test
    public void testSetReconnectionDelay() throws Exception {
        // Create a minimal concrete subclass of the abstract class.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op
            }
        };

        // 1. Verify that a valid Duration is stored correctly.
        Duration fiveSeconds = Duration.valueOf("5 seconds");
        appender.setReconnectionDelay(fiveSeconds);

        Field reconDelayField = AbstractSocketAppender.class.getDeclaredField("reconnectionDelay");
        reconDelayField.setAccessible(true);
        Duration storedDelay = (Duration) reconDelayField.get(appender);
        assertEquals("Reconnection delay should be set to the supplied value", fiveSeconds, storedDelay);

        // 2. Verify that passing null results in IllegalArgumentException.
        try {
            appender.setReconnectionDelay(null);
            fail("Expected IllegalArgumentException when passing null to setReconnectionDelay");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
