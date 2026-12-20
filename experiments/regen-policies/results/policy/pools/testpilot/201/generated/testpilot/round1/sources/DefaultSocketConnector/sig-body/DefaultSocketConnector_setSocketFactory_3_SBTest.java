package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.SocketFactory;
import java.lang.reflect.Field;
import org.mockito.Mockito;

public class DefaultSocketConnector_setSocketFactory_3_SBTest {

    @Test
    public void testSetSocketFactory() throws Exception {
        // Arrange: create a connector and a mock SocketFactory
        DefaultSocketConnector connector = new DefaultSocketConnector();
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);

        // Act: set the mock factory on the connector
        connector.setSocketFactory(mockFactory);

        // Assert: the private field "socketFactory" now holds the mock instance
        Field socketFactoryField = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        socketFactoryField.setAccessible(true);
        Object actualFactory = socketFactoryField.get(connector);
        assertSame("The socketFactory field should reference the mock instance set via setSocketFactory",
                mockFactory, actualFactory);
    }
}
