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
 * Tests for {@link AbstractSocketAppender#setAcceptConnectionTimeout(int)}.
 */
public class AbstractSocketAppender_setAcceptConnectionTimeout_17_SDTest {

    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        // Create a real‑method mock of the abstract class so that we can invoke the
        // concrete setter without having to provide a full concrete implementation.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender =
                (AbstractSocketAppender<Object>) Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Define a timeout value and invoke the method under test.
        int expectedTimeout = 12345;
        appender.setAcceptConnectionTimeout(expectedTimeout);

        // Use reflection to read the (normally) private field that stores the value.
        Field timeoutField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        timeoutField.setAccessible(true);
        int actualTimeout = (int) timeoutField.get(appender);

        // Verify that the setter correctly stored the value.
        assertEquals("The acceptConnectionTimeout field should be set to the value passed to the setter",
                     expectedTimeout, actualTimeout);
    }
}
