package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link AbstractServerSocketAppender#setPort(int)}.
 */
public class AbstractServerSocketAppender_setPort_9_SBTest {

    /**
     * Minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiating the abstract class.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void startServer() {
            // no‑op for test
        }

        @Override
        protected void stopServer() {
            // no‑op for test
        }

        @Override
        protected void postProcessEvent(Object event) {
            // no‑op for test
        }

        @Override
        protected PreSerializationTransformer<Object> getPST() {
            // simple transformer that returns the string representation of the event as bytes
            return new PreSerializationTransformer<Object>() {
                @Override
                public byte[] transform(Object event) {
                    return (event == null ? "null" : event.toString()).getBytes();
                }
            };
        }

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }
    }

    @Test
    public void testSetPort() throws Exception {
        TestAppender appender = new TestAppender();

        // set a specific port
        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // use reflection to read the protected/private field 'port'
        Field portField = AbstractServerSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = (int) portField.get(appender);

        assertEquals("Port should be set to the value passed to setPort()", expectedPort, actualPort);
    }
}
