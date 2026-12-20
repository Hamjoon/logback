package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Unit test for {@link AbstractSocketAppender#setAcceptConnectionTimeout(int)}.
 */
public class AbstractSocketAppender_setAcceptConnectionTimeout_17_SBDTest {

    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        // Create a mock of the abstract class that calls real methods for concrete implementations.
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender = (AbstractSocketAppender<Object>)
                Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        int expectedTimeout = 7_500; // milliseconds
        appender.setAcceptConnectionTimeout(expectedTimeout);

        // Verify that the private field was updated correctly via reflection.
        Field timeoutField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        timeoutField.setAccessible(true);
        int actualTimeout = (int) timeoutField.get(appender);

        assertEquals("The acceptConnectionTimeout field should be set to the value passed to the setter.",
                expectedTimeout, actualTimeout);
    }
}
