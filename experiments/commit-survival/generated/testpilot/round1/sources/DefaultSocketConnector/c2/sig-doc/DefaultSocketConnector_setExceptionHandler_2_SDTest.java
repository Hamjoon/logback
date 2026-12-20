package ch.qos.logback.core.net;

import ch.qos.logback.core.net.DefaultSocketConnector;
import ch.qos.logback.core.net.ExceptionHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link DefaultSocketConnector#setExceptionHandler(ExceptionHandler)}.
 */
public class DefaultSocketConnector_setExceptionHandler_2_SDTest {

    @Test
    public void testSetExceptionHandler() throws Exception {
        // Arrange: create a connector and a mock exception handler
        DefaultSocketConnector connector = new DefaultSocketConnector();
        ExceptionHandler mockHandler = Mockito.mock(ExceptionHandler.class);

        // Act: set the exception handler
        connector.setExceptionHandler(mockHandler);

        // Assert: the private field that stores the handler now references the mock
        Field handlerField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        handlerField.setAccessible(true);
        Object actualHandler = handlerField.get(connector);
        assertSame("The exception handler should be stored correctly", mockHandler, actualHandler);
    }
}
