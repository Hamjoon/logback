package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import ch.qos.logback.core.util.CloseUtil;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Test for {@link AbstractSocketAppender#setAcceptConnectionTimeout(int)}.
 */
public class AbstractSocketAppender_setAcceptConnectionTimeout_17_SBTest {

    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        // Create a real‑method mock of the abstract class so that concrete methods are executed.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender = (AbstractSocketAppender<Object>)
                Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Access the private field that stores the timeout.
        Field timeoutField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        timeoutField.setAccessible(true);

        // Verify the default value (should be 0 before any setter call).
        assertEquals("Default acceptConnectionTimeout should be 0", 0, timeoutField.getInt(appender));

        // Set a new timeout value.
        int newTimeout = 12345;
        appender.setAcceptConnectionTimeout(newTimeout);

        // Verify that the field was updated accordingly.
        assertEquals("acceptConnectionTimeout should be updated by setter", newTimeout,
                timeoutField.getInt(appender));
    }
}
