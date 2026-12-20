package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.SocketFactory;
import java.lang.reflect.Field;
import java.net.InetAddress;

/**
 * Tests for {@link DefaultSocketConnector#setSocketFactory(SocketFactory)}.
 */
public class DefaultSocketConnector_setSocketFactory_3_STest {

    @Test
    public void testSetSocketFactory() throws Exception {
        // Arrange: create the connector with a valid constructor and a mock SocketFactory
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 0;                     // dummy port
        long connectionTimeout = 0L;      // dummy timeout
        long reconnectionDelay = 0L;      // dummy delay
        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, connectionTimeout, reconnectionDelay);
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);

        // Act: set the mock factory on the connector
        connector.setSocketFactory(mockFactory);

        // Assert: the private field "socketFactory" now holds the mock instance
        Field sfField = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        sfField.setAccessible(true);
        Object actualFactory = sfField.get(connector);

        assertSame(
                "The socketFactory field should reference the mock instance set via setSocketFactory",
                mockFactory,
                actualFactory
        );
    }
}
