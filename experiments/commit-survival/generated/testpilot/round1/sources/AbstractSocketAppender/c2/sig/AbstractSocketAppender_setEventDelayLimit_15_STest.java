package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link AbstractSocketAppender#setEventDelayLimit(Duration)}.
 */
public class AbstractSocketAppender_setEventDelayLimit_15_STest {

    @Test
    public void testSetEventDelayLimit() throws Exception {
        // Create a real‑method mock of the abstract class so we can invoke the concrete setter.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender = Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Prepare a Duration instance and invoke the method under test.
        Duration expected = Duration.buildByMilliseconds(1234);
        appender.setEventDelayLimit(expected);

        // Use reflection to read the private field that stores the value.
        java.lang.reflect.Field field = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
        field.setAccessible(true);
        Object actual = field.get(appender);

        // Verify that the field now holds the exact Duration instance we supplied.
        assertSame("setEventDelayLimit should store the provided Duration instance", expected, actual);
    }
}
