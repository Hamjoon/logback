package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link AbstractServerSocketAppender#getPort()}.
 */
public class AbstractServerSocketAppender_getPort_8_STest {

    @Test
    public void testGetPort() {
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
            protected PreSerializationTransformer<Object> getPST() {
                // Simple transformer that returns an empty byte array.
                return new PreSerializationTransformer<Object>() {
                    @Override
                    public byte[] transform(Object event) {
                        return new byte[0];
                    }
                };
            }
        };

        // Set a known port value.
        int expectedPort = 12345;
        appender.setPort(expectedPort);

        // Verify that getPort() returns the value that was set.
        assertEquals("The port returned by getPort() should match the value set via setPort()",
                     expectedPort, appender.getPort());
    }
}
