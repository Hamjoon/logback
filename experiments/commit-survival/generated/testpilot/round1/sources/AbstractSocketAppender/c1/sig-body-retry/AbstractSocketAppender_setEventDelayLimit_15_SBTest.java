package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_SBTest {

    @Test
    public void testSetEventDelayLimit() throws Exception {
        // Arrange: use a concrete subclass of AbstractSocketAppender.
        // SocketAppender is a ready‑made concrete implementation that
        // already fulfills all abstract contracts.
        SocketAppender appender = new SocketAppender();

        // A non‑zero Duration instance that we will pass to the setter.
        Duration expected = Duration.buildByMilliseconds(1234L);

        // Act: invoke the public setter.
        appender.setEventDelayLimit(expected);

        // Assert: the protected field 'eventDelayLimit' now holds the exact same instance.
        Field field = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
        field.setAccessible(true);
        Object actual = field.get(appender);
        assertSame("eventDelayLimit should be the exact instance passed to the setter",
                expected, actual);
    }
}
