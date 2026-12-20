package ch.qos.logback.core.net;

import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;

/**
 * Test for {@link AbstractSocketAppender#getEventDelayLimit()}.
 */
public class AbstractSocketAppender_getEventDelayLimit_16_SBTest {

    @Test
    public void testGetEventDelayLimit() {
        // Create a minimal concrete subclass of the abstract class.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected void openSocket() throws IOException {
                // no‑op for test
            }

            @Override
            protected void closeOutputStream() {
                // no‑op for test
            }

            @Override
            protected void writeOut(Object eventObject) throws IOException {
                // no‑op for test
            }

            @Override
            protected void preProcess(Object eventObject) {
                // no‑op for test
            }

            @Override
            protected void postProcess(Object eventObject) {
                // no‑op for test
            }

            @Override
            public void start() {
                // no‑op for test
            }

            @Override
            public void stop() {
                // no‑op for test
            }

            @Override
            public void setRemoteHost(String host) {
                // no‑op for test
            }

            @Override
            public void setPort(int port) {
                // no‑op for test
            }
        };

        // Define the expected Duration and set it via the public setter.
        Duration expected = Duration.buildByMilliseconds(1234);
        appender.setEventDelayLimit(expected);

        // Retrieve the value using the method under test.
        Duration actual = appender.getEventDelayLimit();

        // Verify that the getter returns the same instance that was set.
        assertEquals("The eventDelayLimit returned by getEventDelayLimit() should match the value set via setEventDelayLimit()", expected, actual);
    }
}
