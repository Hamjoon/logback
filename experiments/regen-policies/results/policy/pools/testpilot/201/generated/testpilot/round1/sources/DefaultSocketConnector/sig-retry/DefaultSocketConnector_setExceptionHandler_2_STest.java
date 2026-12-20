package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import ch.qos.logback.core.net.SocketConnector.ExceptionHandler;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.*;

public class DefaultSocketConnector_setExceptionHandler_2_STest {

    @Test
    public void testSetExceptionHandler() throws Exception {
        // Arrange: create a connector with a dummy delay strategy
        DelayStrategy delay = new FixedDelay(0);
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 0; // arbitrary port; we never actually open a socket in this test
        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, delay);

        // Use reflection to access the private 'exceptionHandler' field
        Field handlerField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        handlerField.setAccessible(true);

        // Pre‑condition: the field should be null before we set anything
        assertNull("exceptionHandler should be null before setting", handlerField.get(connector));

        // Act: set a mock ExceptionHandler
        ExceptionHandler mockHandler = Mockito.mock(ExceptionHandler.class);
        connector.setExceptionHandler(mockHandler);

        // Assert: the private field now holds the mock we supplied
        assertSame("exceptionHandler should be the mock we set", mockHandler, handlerField.get(connector));
    }
}
