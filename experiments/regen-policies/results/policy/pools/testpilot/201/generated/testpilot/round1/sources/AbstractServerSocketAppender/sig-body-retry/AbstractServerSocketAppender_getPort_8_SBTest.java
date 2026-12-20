package ch.qos.logback.core.net.server;

import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;

public class AbstractServerSocketAppender_getPort_8_SBTest {

    @Test
    public void testGetPort() {
        // Create a minimal concrete subclass of the abstract appender
        AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {
            @Override
            protected void startServer() {
                // No real server needed for this test
            }

            @Override
            protected void stopServer() {
                // No real server needed for this test
            }

            @Override
            protected void postProcessEvent(Object event) {
                // No processing required
            }

            @Override
            protected void preProcessEvent(Object event) {
                // No processing required
            }

            @Override
            protected void append(Object eventObject) {
                // No actual appending required
            }

            @Override
            protected PreSerializationTransformer<Object> getPST() {
                // Provide a dummy transformer; it will never be used in this test
                return new PreSerializationTransformer<Object>() {
                    @Override
                    public byte[] transform(Object event) {
                        return new byte[0];
                    }
                };
            }
        };

        // Configure the port and start the appender (start() will invoke startServer())
        int expectedPort = 12345;
        appender.setPort(expectedPort);
        appender.start();

        // Verify that getPort() returns the value that was set
        assertEquals("The port returned by getPort() should match the configured value",
                expectedPort, appender.getPort());

        // Clean up
        appender.stop();
    }
}
