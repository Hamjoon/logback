package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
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
        // Arrange: create the connector with a valid constructor and a mock SocketFactory
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 0; // use a non‑binding port for the test
        DelayStrategy delayStrategy = new FixedDelay(0L);
        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, delayStrategy);
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);

        // Act: set the mock factory on the connector
        connector.setSocketFactory(mockFactory);

        // Assert: the private field "socketFactory" now holds the mock instance
        Field sfField = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        sfField.setAccessible(true);
        Object actualFactory = sfField.get(connector);

        assertThat("SocketFactory should be the mock instance set via setSocketFactory",
                actualFactory, Matchers.sameInstance(mockFactory));
    }
}
