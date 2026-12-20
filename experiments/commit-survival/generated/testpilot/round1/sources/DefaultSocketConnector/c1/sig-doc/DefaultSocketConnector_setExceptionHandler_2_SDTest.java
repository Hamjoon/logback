package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link DefaultSocketConnector#setExceptionHandler(ch.qos.logback.core.net.ExceptionHandler)}.
 */
public class DefaultSocketConnector_setExceptionHandler_2_SDTest {

    @Test
    public void testSetExceptionHandler() throws Exception {
        // Arrange: create a connector with a dummy delay strategy
        DelayStrategy delayStrategy = new FixedDelay(0);
        DefaultSocketConnector connector = new DefaultSocketConnector(delayStrategy);

        // Create a mock ExceptionHandler
        ExceptionHandler mockHandler = Mockito.mock(ExceptionHandler.class);

        // Act: set the mock handler
        connector.setExceptionHandler(mockHandler);

        // Use reflection to obtain the private field that stores the handler
        Field handlerField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        handlerField.setAccessible(true);
        Object storedHandler = handlerField.get(connector);

        // Assert: the stored handler is the same instance we set
        assertSame("ExceptionHandler should be stored correctly", mockHandler, storedHandler);

        // Act again: set the handler to null
        connector.setExceptionHandler(null);
        Object clearedHandler = handlerField.get(connector);

        // Assert: the field should now be null
        assertNull("ExceptionHandler should be cleared when set to null", clearedHandler);
    }
}
