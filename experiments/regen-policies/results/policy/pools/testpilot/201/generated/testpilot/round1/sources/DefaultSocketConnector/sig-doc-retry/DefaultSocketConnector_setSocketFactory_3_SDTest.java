package ch.qos.logback.core.net;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.InetAddress;
import javax.net.SocketFactory;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link DefaultSocketConnector#setSocketFactory(javax.net.SocketFactory)}.
 */
public class DefaultSocketConnector_setSocketFactory_3_SDTest {

    @Test
    public void testSetSocketFactory() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock a SocketFactory
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);

        // DefaultSocketConnector does not have a no‑arg constructor.
        // Use the constructor that takes an InetAddress, a port and a DelayStrategy.
        InetAddress address = InetAddress.getByName("testhost");
        DefaultSocketConnector connector = new DefaultSocketConnector(address, 9999, new FixedDelay(0));

        // ----- act -----------------------------------------------------------
        connector.setSocketFactory(mockFactory);

        // ----- assert --------------------------------------------------------
        // Verify that the connector stored the supplied factory.
        java.lang.reflect.Field factoryField = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        factoryField.setAccessible(true);
        Object storedFactory = factoryField.get(connector);
        assertSame("Connector should store the SocketFactory supplied via setSocketFactory()", mockFactory, storedFactory);
    }
}
