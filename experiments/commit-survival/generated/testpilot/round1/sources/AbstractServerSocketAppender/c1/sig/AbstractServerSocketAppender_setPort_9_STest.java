package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Test for {@link AbstractServerSocketAppender#setPort(int)}.
 */
public class AbstractServerSocketAppender_setPort_9_STest {

    @Test
    public void testSetPort() throws Exception {
        // Create a partial mock that calls real methods so we can inspect the internal state.
        @SuppressWarnings("unchecked")
        AbstractServerSocketAppender<Object> appender =
                (AbstractServerSocketAppender<Object>) Mockito.mock(AbstractServerSocketAppender.class,
                        Mockito.CALLS_REAL_METHODS);

        // Initially the default port should be 0 (as defined in the class).
        assertEquals(0, getPort(appender));

        // Set a normal positive port and verify the field is updated.
        appender.setPort(8080);
        assertEquals(8080, getPort(appender));

        // Set a negative value – the method does not validate the range, it simply stores the value.
        appender.setPort(-1);
        assertEquals(-1, getPort(appender));
    }

    /**
     * Uses reflection to read the protected {@code port} field from {@link AbstractServerSocketAppender}.
     */
    private static int getPort(AbstractServerSocketAppender<?> appender) throws Exception {
        Field portField = AbstractServerSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);
        return (int) portField.get(appender);
    }
}
