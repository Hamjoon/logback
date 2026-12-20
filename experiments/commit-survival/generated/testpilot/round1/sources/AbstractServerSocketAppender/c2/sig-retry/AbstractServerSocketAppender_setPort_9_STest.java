package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link AbstractServerSocketAppender#setPort(int)}.
 */
public class AbstractServerSocketAppender_setPort_9_STest {

    @Test
    public void testSetPort() throws Exception {
        // Create a minimal concrete subclass of the abstract class.
        AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {
            @Override
            protected void startServer() {
                // no‑op for test
            }

            @Override
            protected void stopServer() {
                // no‑op for test
            }

            @Override
            protected void postProcessEvent(Object eventObject) {
                // no‑op for test
            }

            @Override
            protected PreSerializationTransformer<Object> getPST() {
                // Simple transformer that returns the object's string representation as bytes.
                return new PreSerializationTransformer<Object>() {
                    @Override
                    public byte[] transform(Object o) {
                        return (o == null ? "" : o.toString()).getBytes();
                    }
                };
            }
        };

        int expectedPort = 54321;
        appender.setPort(expectedPort);

        // Use reflection to read the private 'port' field and verify it was set.
        Field portField = AbstractServerSocketAppender.class.getDeclaredField("port");
        portField.setAccessible(true);
        int actualPort = (int) portField.get(appender);

        assertEquals("The port field should be set to the value passed to setPort()", expectedPort, actualPort);
    }
}
