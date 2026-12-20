package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.net.InetAddress;
import org.mockito.Mockito;

/**
 * Tests for {@link DefaultSocketConnector#setExceptionHandler(ExceptionHandler)}.
 */
public class DefaultSocketConnector_setExceptionHandler_2_SDTest {

    @Test
    public void testSetExceptionHandler() throws Exception {
        // Arrange: create a connector with dummy parameters and a mock exception handler
        DefaultSocketConnector connector = new DefaultSocketConnector(
                InetAddress.getByName("127.0.0.1"), // any reachable address
                0,                                 // dummy port
                0L,                                // reconnection delay
                0L                                 // max reconnection delay
        );
        DefaultSocketConnector.ExceptionHandler mockHandler =
                Mockito.mock(DefaultSocketConnector.ExceptionHandler.class);

        // Act: set the exception handler
        connector.setExceptionHandler(mockHandler);

        // Assert: the private field that stores the handler now references the mock
        Field handlerField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        handlerField.setAccessible(true);
        Object actualHandler = handlerField.get(connector);
        assertSame("The exception handler should be stored correctly", mockHandler, actualHandler);
    }
}
