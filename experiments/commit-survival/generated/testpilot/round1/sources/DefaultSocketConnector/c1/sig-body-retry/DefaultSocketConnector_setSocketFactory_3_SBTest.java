package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import javax.net.SocketFactory;
import java.lang.reflect.Field;
import java.net.InetAddress;

import org.mockito.Mockito;

/**
 * Tests for {@link DefaultSocketConnector#setSocketFactory(SocketFactory)}.
 */
public class DefaultSocketConnector_setSocketFactory_3_SBTest {

    @Test
    public void testSetSocketFactory() throws Exception {
        // Arrange: create the connector with a minimal valid constructor and a mock SocketFactory
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 0;
        long reconnectionDelay = 0L;
        long timeout = 0L;
        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, reconnectionDelay, timeout);
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);

        // Act: set the mock factory
        connector.setSocketFactory(mockFactory);

        // Assert: the private field "socketFactory" now holds the mock instance
        Field field = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        field.setAccessible(true);
        Object actualFactory = field.get(connector);
        assertSame("The socketFactory field should be set to the mock instance",
                mockFactory, actualFactory);
    }
}
