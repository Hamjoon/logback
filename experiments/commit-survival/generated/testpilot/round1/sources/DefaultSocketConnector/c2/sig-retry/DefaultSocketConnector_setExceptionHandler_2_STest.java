package ch.qos.logback.core.net;

import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.net.InetAddress;
import org.mockito.Mockito;

/**
 * Tests for {@link DefaultSocketConnector#setExceptionHandler(ch.qos.logback.core.net.ExceptionHandler)}.
 */
public class DefaultSocketConnector_setExceptionHandler_2_STest {

    @Test
    public void testSetExceptionHandler() throws Exception {
        // Arrange: create a connector with a dummy delay strategy.
        // Use a loopback address and an arbitrary port (0 means any free port).
        InetAddress address = InetAddress.getByName("127.0.0.1");
        DefaultSocketConnector connector = new DefaultSocketConnector(address, 0, new FixedDelay(0));

        // Create a mock ExceptionHandler.
        ExceptionHandler mockHandler = Mockito.mock(ExceptionHandler.class);

        // Act: set the mock handler.
        connector.setExceptionHandler(mockHandler);

        // Assert: the private field "exceptionHandler" now holds the mock instance.
        Field handlerField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        handlerField.setAccessible(true);
        Object fieldValue = handlerField.get(connector);

        assertSame("ExceptionHandler should be set to the mock instance", mockHandler, fieldValue);
    }
}
