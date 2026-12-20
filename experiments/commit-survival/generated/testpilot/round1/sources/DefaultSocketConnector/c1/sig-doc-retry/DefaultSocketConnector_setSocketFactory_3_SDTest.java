package ch.qos.logback.core.net;

import ch.qos.logback.core.net.DefaultSocketConnector;
import ch.qos.logback.core.net.DelayStrategy;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import javax.net.SocketFactory;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link DefaultSocketConnector#setSocketFactory(SocketFactory)}.
 */
public class DefaultSocketConnector_setSocketFactory_3_SDTest {

    @Test
    public void testSetSocketFactory() throws Exception {
        // Arrange: create the connector using a constructor that is available in this version
        // of Logback and a mock SocketFactory.
        DelayStrategy mockDelayStrategy = Mockito.mock(DelayStrategy.class);
        DefaultSocketConnector connector = new DefaultSocketConnector(null, 0, mockDelayStrategy);
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);

        // Act: set the mock factory on the connector
        connector.setSocketFactory(mockFactory);

        // Assert: the private field 'socketFactory' now holds the mock instance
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
