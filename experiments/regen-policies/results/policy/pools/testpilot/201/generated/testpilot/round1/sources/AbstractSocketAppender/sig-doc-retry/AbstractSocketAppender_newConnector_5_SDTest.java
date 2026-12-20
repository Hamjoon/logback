package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.encoder.PatternLayoutEncoder;
import org.junit.Test;

import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.*;

public class AbstractSocketAppender_newConnector_5_SDTest {

    /**
     * Minimal concrete implementation of {@link AbstractSocketAppender}
     * that satisfies the abstract contract for the purpose of this test.
     */
    private static class TestAppender extends AbstractSocketAppender<Object> {
        @Override
        public PatternLayoutEncoder getPST() {
            // The test does not need a real encoder – returning {@code null} is sufficient.
            return null;
        }
    }

    @Test
    public void testNewConnector() throws Exception {
        // Arrange – create a concrete instance of the abstract class
        AbstractSocketAppender<Object> appender = new TestAppender();

        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 12345;
        long initialDelay = 100L;
        long retryDelay = 200L;

        // Act – invoke the protected method via the concrete subclass
        SocketConnector connector = appender.newConnector(address, port, initialDelay, retryDelay);

        // Assert – the returned object must be the default implementation
        assertNotNull("Connector should not be null", connector);

        // The default implementation is a private static inner class named DefaultSocketConnector
        Class<?> expectedClass = Class.forName(
                "ch.qos.logback.core.net.AbstractSocketAppender$DefaultSocketConnector");
        assertEquals("Connector should be an instance of DefaultSocketConnector",
                expectedClass, connector.getClass());

        // Verify that the constructor arguments were stored correctly
        Field addressField = expectedClass.getDeclaredField("address");
        addressField.setAccessible(true);
        assertEquals("Address field should match the supplied value",
                address, addressField.get(connector));

        Field portField = expectedClass.getDeclaredField("port");
        portField.setAccessible(true);
        assertEquals("Port field should match the supplied value",
                port, portField.getInt(connector));

        Field initialDelayField = expectedClass.getDeclaredField("initialDelay");
        initialDelayField.setAccessible(true);
        assertEquals("InitialDelay field should match the supplied value",
                initialDelay, initialDelayField.getLong(connector));

        Field retryDelayField = expectedClass.getDeclaredField("retryDelay");
        retryDelayField.setAccessible(true);
        assertEquals("RetryDelay field should match the supplied value",
                retryDelay, retryDelayField.getLong(connector));
    }
}
