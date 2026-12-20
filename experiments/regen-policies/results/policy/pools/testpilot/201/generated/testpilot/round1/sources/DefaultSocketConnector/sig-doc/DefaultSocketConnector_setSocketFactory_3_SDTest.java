package ch.qos.logback.core.net;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.Socket;
import java.net.SocketFactory;

import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.fail;

/**
 * Tests for {@link DefaultSocketConnector#setSocketFactory(java.net.SocketFactory)}.
 */
public class DefaultSocketConnector_setSocketFactory_3_SDTest {

    @Test
    public void testSetSocketFactory() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock a SocketFactory that returns a mock Socket
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.when(mockFactory.createSocket("testhost", 9999)).thenReturn(mockSocket);

        // configure the connector to use the mock factory
        DefaultSocketConnector connector = new DefaultSocketConnector();
        connector.setRemoteHost("testhost");
        connector.setPort(9999);
        connector.setSocketFactory(mockFactory);
        // avoid any delay when the connector tries to reconnect
        connector.setReconnectionDelay(new FixedDelay(0));

        // ----- act -----------------------------------------------------------
        try {
            connector.start(); // should invoke mockFactory.createSocket(...)
        } catch (Exception e) {
            fail("Connector.start() threw an unexpected exception: " + e);
        }

        // ----- assert --------------------------------------------------------
        // verify that the factory was used with the expected host/port
        Mockito.verify(mockFactory).createSocket("testhost", 9999);
        // the connector should now hold a non‑null socket (the mock we supplied)
        // we use reflection because the socket field is protected in the class.
        java.lang.reflect.Field socketField = DefaultSocketConnector.class.getDeclaredField("socket");
        socketField.setAccessible(true);
        Object socketValue = socketField.get(connector);
        assertNotNull("Connector should have stored the socket returned by the factory", socketValue);
        // clean up
        connector.stop();
    }
}
