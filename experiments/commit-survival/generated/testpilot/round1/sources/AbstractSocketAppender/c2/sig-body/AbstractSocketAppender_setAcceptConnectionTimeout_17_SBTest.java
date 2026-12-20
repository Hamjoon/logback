package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link AbstractSocketAppender#setAcceptConnectionTimeout(int)}.
 */
public class AbstractSocketAppender_setAcceptConnectionTimeout_17_SBTest {

    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        // Create a partial mock that calls real methods (so the concrete setter is executed)
        @SuppressWarnings("unchecked")
        AbstractSocketAppender<Object> appender = (AbstractSocketAppender<Object>)
                Mockito.mock(AbstractSocketAppender.class, Mockito.CALLS_REAL_METHODS);

        // Define a test timeout value
        int testTimeout = 7_500; // milliseconds

        // Invoke the method under test
        appender.setAcceptConnectionTimeout(testTimeout);

        // Use reflection to read the private field that stores the timeout
        Field timeoutField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        timeoutField.setAccessible(true);
        int actualTimeout = (int) timeoutField.get(appender);

        // Verify that the setter stored the exact value we passed
        assertEquals("acceptConnectionTimeout should be set to the value supplied to the setter",
                testTimeout, actualTimeout);
    }
}
