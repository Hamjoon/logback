package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;
import javax.net.SocketFactory;
import java.lang.reflect.Field;
import java.net.InetAddress;
import org.mockito.Mockito;

/**
 * Test that {@link DefaultSocketConnector#setSocketFactory(SocketFactory)} correctly
 * stores the provided factory in the private {@code socketFactory} field.
 */
public class DefaultSocketConnector_setSocketFactory_3_SBTest {

    @Test
    public void testSetSocketFactory() throws Exception {
        // Arrange: create a connector with a minimal viable constructor
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 0; // dummy port, the connector will never actually open a socket in this test
        DelayStrategy delayStrategy = new FixedDelay(0L);
        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, delayStrategy);

        // Create a mock SocketFactory
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);

        // Act: set the mock factory on the connector
        connector.setSocketFactory(mockFactory);

        // Assert: the private field "socketFactory" now holds the mock instance
        Field socketFactoryField = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Object actualFactory = socketFactoryField.get(connector);
        assertSame(
                "The socketFactory field should reference the mock instance set via setSocketFactory",
                mockFactory,
                actualFactory
        );
    }
}
