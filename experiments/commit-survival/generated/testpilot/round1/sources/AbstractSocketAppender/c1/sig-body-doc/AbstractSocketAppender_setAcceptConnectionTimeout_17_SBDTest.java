package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Unit test for {@link AbstractSocketAppender#setAcceptConnectionTimeout(int)}.
 */
public class AbstractSocketAppender_setAcceptConnectionTimeout_17_SBDTest {

    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        // AbstractSocketAppender is abstract, so we provide a minimal concrete implementation.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op for testing
            }

            @Override
            public void start() {
                // no‑op for testing
            }

            @Override
            public void stop() {
                // no‑op for testing
            }
        };

        int expectedTimeout = 7_500; // arbitrary positive value
        appender.setAcceptConnectionTimeout(expectedTimeout);

        // Use reflection to read the (protected) field that stores the timeout.
        Field timeoutField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        timeoutField.setAccessible(true);
        int actualTimeout = (int) timeoutField.get(appender);

        assertEquals("The acceptConnectionTimeout field should be updated by the setter",
                     expectedTimeout, actualTimeout);
    }
}
