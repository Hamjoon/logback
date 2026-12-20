package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import javax.net.SocketFactory;
import java.net.InetAddress;
import org.mockito.Mockito;

/**
 * Tests for {@link DefaultSocketConnector#setSocketFactory(SocketFactory)}.
 */
public class DefaultSocketConnector_setSocketFactory_3_SBTest {

    @Test
    public void testSetSocketFactory() throws Exception {
        // Arrange: create a connector and a mock SocketFactory
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 0;
        long reconnectionDelay = 0L;
        long maxDelay = 0L;
        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, reconnectionDelay, maxDelay);
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);

        // Act: set the mock factory on the connector
        connector.setSocketFactory(mockFactory);

        // Assert: the private field "socketFactory" now holds the mock instance
        Field socketFactoryField = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Object fieldValue = socketFactoryField.get(connector);
        assertSame(
                "The socketFactory field should contain the instance passed to setSocketFactory",
                mockFactory,
                fieldValue);
    }
}
