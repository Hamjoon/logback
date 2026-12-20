package ch.qos.logback.core.net;

import java.lang.reflect.Field;
import java.net.InetAddress;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link DefaultSocketConnector#setExceptionHandler(ExceptionHandler)}.
 */
public class DefaultSocketConnector_setExceptionHandler_2_SBTest {

    @Test
    public void testSetExceptionHandler() throws Exception {
        // Arrange: create the connector with dummy parameters and a dummy handler
        DefaultSocketConnector connector = new DefaultSocketConnector(
                InetAddress.getByName("127.0.0.1"), // remote address (dummy)
                0,                                 // remote port (dummy)
                0L,                                // reconnection delay (dummy)
                0L                                 // timeout (dummy)
        );

        DefaultSocketConnector.ExceptionHandler dummyHandler = new DefaultSocketConnector.ExceptionHandler() {
            @Override
            public void handleException(Exception e) {
                // no‑op for test
            }
        };

        // Act: set the handler
        connector.setExceptionHandler(dummyHandler);

        // Assert: the private field "exceptionHandler" now references the dummy handler
        Field handlerField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        handlerField.setAccessible(true);
        Object fieldValue = handlerField.get(connector);
        assertSame("ExceptionHandler should be set to the provided instance", dummyHandler, fieldValue);
    }
}
