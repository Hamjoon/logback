package ch.qos.logback.core.net;

import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link DefaultSocketConnector#setExceptionHandler(SocketConnectorExceptionHandler)}.
 */
public class DefaultSocketConnector_setExceptionHandler_2_SDTest {

    @Test
    public void testSetExceptionHandler() throws Exception {
        // Arrange: create a connector with dummy parameters and a mock exception handler
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 0;
        // DefaultSocketConnector requires a DelayStrategy; we can mock it.
        DelayStrategy delayStrategy = Mockito.mock(DelayStrategy.class);
        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, delayStrategy);

        SocketConnectorExceptionHandler mockHandler =
                Mockito.mock(SocketConnectorExceptionHandler.class);

        // Act: set the mock handler
        connector.setExceptionHandler(mockHandler);

        // Assert: the private field that stores the handler now references the mock
        Field handlerField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        handlerField.setAccessible(true);
        Object fieldValue = handlerField.get(connector);

        assertSame(
                "The exception handler set via setExceptionHandler should be stored internally",
                mockHandler,
                fieldValue);
    }
}
