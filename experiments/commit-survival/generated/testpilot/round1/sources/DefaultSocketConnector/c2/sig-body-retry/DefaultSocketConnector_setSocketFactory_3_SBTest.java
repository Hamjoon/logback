package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.net.InetAddress;

import javax.net.SocketFactory;

import org.mockito.Mockito;

/**
 * Test that {@link DefaultSocketConnector#setSocketFactory(SocketFactory)} correctly
 * stores the provided {@link SocketFactory} in the private {@code socketFactory} field.
 */
public class DefaultSocketConnector_setSocketFactory_3_SBTest {

    @Test
    public void testSetSocketFactory() throws Exception {
        // Arrange: create a connector with a minimal valid constructor call
        InetAddress localhost = InetAddress.getByName("127.0.0.1");
        int port = 0; // port is irrelevant for this test
        DelayStrategy delayStrategy = Mockito.mock(DelayStrategy.class);
        DefaultSocketConnector connector = new DefaultSocketConnector(localhost, port, delayStrategy);

        // Create a mock SocketFactory
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);

        // Act: set the mock factory
        connector.setSocketFactory(mockFactory);

        // Assert: the private field 'socketFactory' now holds the mock instance
        Field socketFactoryField = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Object fieldValue = socketFactoryField.get(connector);
        assertSame("The socketFactory field should be set to the mock instance", mockFactory, fieldValue);
    }
}
