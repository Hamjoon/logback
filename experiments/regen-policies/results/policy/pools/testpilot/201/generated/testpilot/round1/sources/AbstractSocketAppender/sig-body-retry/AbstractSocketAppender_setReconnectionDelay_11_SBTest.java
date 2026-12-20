package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setReconnectionDelay_11_SBTest {

    /**
     * Verifies that {@link AbstractSocketAppender#setReconnectionDelay(Duration)} stores the
     * supplied {@link Duration} (including {@code null}) in the private {@code reconnectionDelay}
     * field.
     */
    @Test
    public void testSetReconnectionDelay() throws Exception {
        // Create a real‑method mock of the abstract class so that concrete methods (like
        // setReconnectionDelay) are executed while abstract methods are left stubbed.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender =
                (AbstractSocketAppender<Object>) Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // 1. Set a non‑null Duration and verify it is stored unchanged.
        Duration fiveSeconds = Duration.buildDuration("5 seconds");
        appender.setReconnectionDelay(fiveSeconds);
        assertSame(
                "The reconnectionDelay field should contain the exact Duration instance set",
                fiveSeconds,
                getReconnectionDelayField(appender));

        // 2. Set null and verify the field becomes null.
        appender.setReconnectionDelay(null);
        assertNull(
                "The reconnectionDelay field should be null after setting null",
                getReconnectionDelayField(appender));
    }

    /**
     * Helper that reads the private {@code reconnectionDelay} field via reflection.
     */
    private Duration getReconnectionDelayField(AbstractSocketAppender<?> appender) throws Exception {
        Field f = AbstractSocketAppender.class.getDeclaredField("reconnectionDelay");
        f.setAccessible(true);
        return (Duration) f.get(appender);
    }
}
