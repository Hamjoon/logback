package ch.qos.logback.core.net;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.Socket;

/**
 * Tests for {@link DefaultSocketConnector#setSocketFactory(SocketFactory)}.
 */
public class DefaultSocketConnector_setSocketFactory_3_STest {

    @Test
    public void testSetSocketFactory() throws Exception {
        // ----- arrange -------------------------------------------------------
        DefaultSocketConnector connector = new DefaultSocketConnector();

        // Minimal configuration required before start() can be called.
        connector.setRemoteHost("localhost");
        connector.setPort(0);                     // port 0 prevents a real network call
        connector.setReconnectionDelay(new FixedDelay(0)); // no reconnection loop

        // Mock a SocketFactory and a Socket that it will return.
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        Mockito.when(mockFactory.createSocket(Mockito.anyString(), Mockito.anyInt()))
               .thenReturn(mockSocket);

        // ----- act -----------------------------------------------------------
        connector.setSocketFactory(mockFactory);

        // ----- assert --------------------------------------------------------
        // 1. The private field must now hold the mock instance.
        Field sfField = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        sfField.setAccessible(true);
        Object fieldValue = sfField.get(connector);
        assertSame("SocketFactory should be set to the mock instance", mockFactory, fieldValue);

        // 2. When the connector is started it must delegate socket creation to the factory.
        connector.start();

        // give the connector a tiny window to invoke the factory (it runs in the same thread for this test)
        Thread.sleep(100);

        Mockito.verify(mockFactory).createSocket("localhost", 0);

        // ----- cleanup -------------------------------------------------------
        connector.stop();
    }
}
