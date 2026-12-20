package ch.qos.logback.core.net;

import ch.qos.logback.core.net.DefaultSocketConnector;
import ch.qos.logback.core.net.ExceptionHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefaultSocketConnector#setExceptionHandler(ExceptionHandler)}.
 */
public class DefaultSocketConnector_setExceptionHandler_2_SBTest {

    @Test
    public void testSetExceptionHandler() throws Exception {
        // Arrange: create the connector and a dummy handler
        DefaultSocketConnector connector = new DefaultSocketConnector();
        ExceptionHandler dummyHandler = new ExceptionHandler() {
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
