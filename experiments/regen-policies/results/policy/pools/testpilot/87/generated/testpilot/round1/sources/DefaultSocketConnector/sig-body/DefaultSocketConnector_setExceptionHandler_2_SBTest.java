package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link DefaultSocketConnector#setExceptionHandler(ExceptionHandler)}.
 */
public class DefaultSocketConnector_setExceptionHandler_2_SBTest {

    @Test
    public void testSetExceptionHandler() throws Exception {
        // Create the connector (uses the default constructor)
        DefaultSocketConnector connector = new DefaultSocketConnector();

        // Access the private field that stores the handler
        Field handlerField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        handlerField.setAccessible(true);

        // Initially the handler should be null
        assertNull("Exception handler should be null before setting", handlerField.get(connector));

        // Set a mock handler and verify it is stored
        ExceptionHandler mockHandler = Mockito.mock(ExceptionHandler.class);
        connector.setExceptionHandler(mockHandler);
        assertSame("Exception handler should be the mock that was set", mockHandler, handlerField.get(connector));

        // Reset the handler to null and verify
        connector.setExceptionHandler(null);
        assertNull("Exception handler should be null after resetting", handlerField.get(connector));
    }
}
