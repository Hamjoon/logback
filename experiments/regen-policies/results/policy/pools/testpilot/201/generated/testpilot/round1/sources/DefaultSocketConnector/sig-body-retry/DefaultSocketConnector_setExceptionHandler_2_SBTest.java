package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.net.InetAddress;

/**
 * Tests for {@link DefaultSocketConnector#setExceptionHandler(ch.qos.logback.core.net.ExceptionHandler)}.
 */
public class DefaultSocketConnector_setExceptionHandler_2_SBTest {

    @Test
    public void testSetExceptionHandler() throws Exception {
        // Arrange: create a connector with dummy parameters and a mock exception handler
        InetAddress address = InetAddress.getByName("127.0.0.1");
        DelayStrategy delayStrategy = new FixedDelay(0L);
        DefaultSocketConnector connector = new DefaultSocketConnector(address, 0, delayStrategy);
        ExceptionHandler mockHandler = Mockito.mock(ExceptionHandler.class);

        // Act: set the mock handler
        connector.setExceptionHandler(mockHandler);

        // Use reflection to read the private field 'exceptionHandler'
        Field handlerField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        handlerField.setAccessible(true);
        Object fieldValue = handlerField.get(connector);

        // Assert: the field should reference the mock we set
        assertSame("ExceptionHandler should be set to the mock instance", mockHandler, fieldValue);

        // Act again: set the handler to null
        connector.setExceptionHandler(null);
        Object nullFieldValue = handlerField.get(connector);

        // Assert: the field should now be null
        assertNull("ExceptionHandler should be null after setting null", nullFieldValue);
    }
}
