package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.io.OutputStream;
import java.io.IOException;

/**
 * Tests for {@link AbstractSocketAppender#setAcceptConnectionTimeout(int)}.
 */
public class AbstractSocketAppender_setAcceptConnectionTimeout_17_STest {

    @Test
    public void testSetAcceptConnectionTimeout() throws Exception {
        // Create a minimal concrete instance of the abstract class.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // No‑op – we only need the instance to invoke the setter.
            }

            // The abstract method required by AbstractSocketAppender.
            @Override
            protected OutputStream getPST() throws IOException {
                // Return a dummy value; it is not used in this test.
                return null;
            }
        };

        // Verify the default (implementation‑specific) value is not the test value.
        int testTimeout = 1234;
        appender.setAcceptConnectionTimeout(testTimeout);

        // Use reflection to read the private field that stores the timeout.
        Field timeoutField = AbstractSocketAppender.class.getDeclaredField("acceptConnectionTimeout");
        timeoutField.setAccessible(true);
        int actualTimeout = (int) timeoutField.get(appender);

        // The setter should have stored the exact value we passed.
        assertEquals(
                "The acceptConnectionTimeout field should be set to the value passed to the setter",
                testTimeout,
                actualTimeout);
    }
}
