package ch.qos.logback.core.net;

import ch.qos.logback.core.net.DefaultSocketConnector;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.SocketFactory;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link DefaultSocketConnector#setSocketFactory(SocketFactory)}.
 */
public class DefaultSocketConnector_setSocketFactory_3_SBTest {

    @Test
    public void testSetSocketFactory() throws Exception {
        // Arrange: create the connector and a mock SocketFactory
        DefaultSocketConnector connector = new DefaultSocketConnector();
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
