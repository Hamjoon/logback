package ch.qos.logback.core.net;

import ch.qos.logback.core.net.DefaultSocketConnector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import javax.net.SocketFactory;
import java.net.InetAddress;
import org.mockito.Mockito;

/**
 * Tests for {@link DefaultSocketConnector#setSocketFactory(SocketFactory)}.
 */
public class DefaultSocketConnector_setSocketFactory_3_SDTest {

    @Test
    public void testSetSocketFactory() throws Exception {
        // Arrange: create the connector using a constructor that matches the available signatures
        // (InetAddress, int, long, long) – we can safely use localhost and dummy values.
        InetAddress localhost = InetAddress.getByName("127.0.0.1");
        int dummyPort = 0;
        long dummyConnectTimeout = 0L;
        long dummySoTimeout = 0L;
        DefaultSocketConnector connector = new DefaultSocketConnector(
                localhost, dummyPort, dummyConnectTimeout, dummySoTimeout);

        // Create a mock SocketFactory
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);

        // Act: set the mock factory on the connector
        connector.setSocketFactory(mockFactory);

        // Assert: the private field "socketFactory" now holds the same instance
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
