package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.net.Socket;
import java.lang.reflect.Field;

public class DefaultSocketConnector_call_1_SBTest {

    @Test
    public void testCall() throws Exception {
        // Mock socket that will be returned on the second attempt
        Socket mockSocket = Mockito.mock(Socket.class);

        // Spy on a real DefaultSocketConnector instance
        DefaultSocketConnector connector = Mockito.spy(new DefaultSocketConnector());

        // Prevent useDefaultsForMissingFields from interfering with the test
        Mockito.doNothing().when(connector).useDefaultsForMissingFields();

        // First call to createSocket returns null, second call returns the mock socket
        Mockito.doReturn(null).doReturn(mockSocket).when(connector).createSocket();

        // Mock a DelayStrategy that returns zero delay (so Thread.sleep returns immediately)
        DelayStrategy mockDelay = Mockito.mock(DelayStrategy.class);
        Mockito.when(mockDelay.nextDelay()).thenReturn(0L);

        // Inject the mocked DelayStrategy into the connector via reflection
        Field delayField = DefaultSocketConnector.class.getDeclaredField("delayStrategy");
        delayField.setAccessible(true);
        delayField.set(connector, mockDelay);

        // Execute the method under test
        Socket result = connector.call();

        // Verify that the returned socket is the one we supplied on the second attempt
        assertSame("call() should return the socket created on the second attempt", mockSocket, result);

        // Verify that createSocket was invoked exactly twice (null then real socket)
        Mockito.verify(connector, Mockito.times(2)).createSocket();

        // Verify that the delay strategy was consulted once between the two attempts
        Mockito.verify(mockDelay, Mockito.times(1)).nextDelay();
    }
}
