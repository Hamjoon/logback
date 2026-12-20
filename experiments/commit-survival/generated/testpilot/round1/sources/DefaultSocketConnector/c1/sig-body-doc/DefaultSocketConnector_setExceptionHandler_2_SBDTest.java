package ch.qos.logback.core.net;

import ch.qos.logback.core.net.DefaultSocketConnector;
import ch.qos.logback.core.net.ExceptionHandler;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

public class DefaultSocketConnector_setExceptionHandler_2_SBDTest {

    @Test
    public void testSetExceptionHandler() throws Exception {
        // Arrange: create a connector and a mock exception handler
        DefaultSocketConnector connector = new DefaultSocketConnector();
        ExceptionHandler mockHandler = Mockito.mock(ExceptionHandler.class);

        // Act: set the handler
        connector.setExceptionHandler(mockHandler);

        // Assert: the private field 'exceptionHandler' should reference the mock handler
        Field handlerField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        handlerField.setAccessible(true);
        Object fieldValue = handlerField.get(connector);
        assertSame("ExceptionHandler should be set to the mock instance", mockHandler, fieldValue);

        // Act: set the handler to null
        connector.setExceptionHandler(null);

        // Assert: the field should now be null
        Object nullFieldValue = handlerField.get(connector);
        assertNull("ExceptionHandler should be null after setting null", nullFieldValue);
    }
}
