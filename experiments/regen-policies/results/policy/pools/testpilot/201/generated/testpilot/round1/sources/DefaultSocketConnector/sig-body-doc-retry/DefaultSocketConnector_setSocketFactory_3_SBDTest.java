package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.SocketFactory;
import java.lang.reflect.Field;
import java.net.InetAddress;

/**
 * Tests for {@link DefaultSocketConnector#setSocketFactory(SocketFactory)}.
 */
public class DefaultSocketConnector_setSocketFactory_3_SBDTest {

    @Test
    public void testSetSocketFactory() throws Exception {
        // Arrange: create a connector with a valid constructor and a mock SocketFactory
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 0; // dummy port; the connector does not attempt a real connection in this test
        DelayStrategy delayStrategy = new FixedDelay(0L);
        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, delayStrategy);

        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);

        // Act: set the mock factory on the connector
        connector.setSocketFactory(mockFactory);

        // Assert: the private field 'socketFactory' now holds the mock instance
        Field socketFactoryField = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Object actualFactory = socketFactoryField.get(connector);
        assertSame("The socketFactory field should reference the mock instance set via setSocketFactory",
                mockFactory, actualFactory);
    }
}
