package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DefaultSocketConnector_setExceptionHandler_2_STest {

    @Test
    public void testSetExceptionHandler() throws Exception {
        // Arrange: create a connector with a dummy delay strategy
        DelayStrategy delay = new FixedDelay(0);
        DefaultSocketConnector connector = new DefaultSocketConnector(delay);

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
