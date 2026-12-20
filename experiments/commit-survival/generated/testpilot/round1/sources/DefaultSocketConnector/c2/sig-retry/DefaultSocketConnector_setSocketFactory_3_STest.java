package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import javax.net.SocketFactory;
import java.net.Socket;
import java.net.InetAddress;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link DefaultSocketConnector#setSocketFactory(javax.net.SocketFactory)}.
 */
public class DefaultSocketConnector_setSocketFactory_3_STest {

    @Test
    public void testSetSocketFactory() throws Exception {
        // Arrange: create a mock SocketFactory and a mock Socket it should return
        SocketFactory mockFactory = Mockito.mock(SocketFactory.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        String testHost = "example.com";
        int testPort = 1234;
        Mockito.when(mockFactory.createSocket(testHost, testPort)).thenReturn(mockSocket);

        // Act: instantiate the connector using a constructor that matches the available API
        InetAddress dummyAddress = InetAddress.getByName("127.0.0.1");
        int dummyPort = 0;
        long reconnectionDelay = 0L;
        long maxDelay = 0L;
        DefaultSocketConnector connector = new DefaultSocketConnector(dummyAddress, dummyPort,
                                                                      reconnectionDelay, maxDelay);
        connector.setSocketFactory(mockFactory);

        // Assert 1: the private field 'socketFactory' must hold the same instance we set
        Field sfField = DefaultSocketConnector.class.getDeclaredField("socketFactory");
        sfField.setAccessible(true);
        Object fieldValue = sfField.get(connector);
        assertSame("socketFactory field should contain the mock we set", mockFactory, fieldValue);

        // Assert 2: invoking the protected createSocket method should delegate to the mock factory
        Method createSocketMethod = DefaultSocketConnector.class.getDeclaredMethod(
                "createSocket", String.class, int.class);
        createSocketMethod.setAccessible(true);
        Object returned = createSocketMethod.invoke(connector, testHost, testPort);
        assertSame("createSocket should return the socket produced by the mock factory",
                mockSocket, returned);

        // Verify that the mock factory was called exactly once with the expected arguments
        Mockito.verify(mockFactory, Mockito.times(1)).createSocket(testHost, testPort);
    }
}
