package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setEventDelayLimit_15_SBDTest {

    @Test
    public void testSetEventDelayLimit() throws Exception {
        // arrange – a concrete (partial) instance of the abstract class
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<String> appender =
                Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // act – set a non‑zero delay limit
        Duration expected = Duration.buildByMilliseconds(123);
        appender.setEventDelayLimit(expected);

        // assert – the private field must contain the same Duration instance
        Field field = AbstractSocketAppender.class.getDeclaredField("eventDelayLimit");
        field.setAccessible(true);
        Duration actual = (Duration) field.get(appender);
        assertEquals("eventDelayLimit should be updated by the setter", expected, actual);

        // act – set a zero delay limit (edge case)
        Duration zero = Duration.buildByMilliseconds(0);
        appender.setEventDelayLimit(zero);
        Duration actualZero = (Duration) field.get(appender);
        assertEquals("eventDelayLimit should accept zero", zero, actualZero);
    }
}
