package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.net.InetAddress;
import javax.net.SocketFactory;
import org.mockito.Mockito;

/**
 * Tests for {@link DefaultSocketConnector#setSocketFactory(SocketFactory)}.
 */
public class DefaultSocketConnector_setSocketFactory_3_SDTest {

    @Test
    public void testSetSocketFactory() throws Exception {
        // Arrange: create a connector with a valid constructor and a mock SocketFactory
        InetAddress address = InetAddress.getByName("127.0.0.1");
        DelayStrategy delay = new FixedDelay(0L);
        DefaultSocketConnector connector = new DefaultSocketConnector(address, 0, delay);
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);

        // Act: set the mock factory on the connector
        connector.setSocketFactory(mockFactory);

        // Assert: the private field "socketFactory" now holds the mock instance
        Field socketFactoryField = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Object fieldValue = socketFactoryField.get(connector);
        assertSame("The socketFactory field should contain the instance passed to setSocketFactory",
                mockFactory, fieldValue);
    }
}
