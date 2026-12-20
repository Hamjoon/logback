package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.net.InetAddress;
import org.mockito.Mockito;

/**
 * Tests for {@link DefaultSocketConnector#setExceptionHandler(ExceptionHandler)}.
 */
public class DefaultSocketConnector_setExceptionHandler_2_SBDTest {

    @Test
    public void testSetExceptionHandler() throws Exception {
        // Arrange: create a connector with dummy parameters
        String dummyHost = "localhost";
        int dummyPort = 0; // port is irrelevant for this test
        DelayStrategy delayStrategy = new FixedDelay(0);
        InetAddress address = InetAddress.getByName(dummyHost);
        DefaultSocketConnector connector = new DefaultSocketConnector(address, dummyPort, delayStrategy);

        // Verify the initial state (no handler set)
        Field handlerField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        handlerField.setAccessible(true);
        assertNull("Exception handler should be null before setting", handlerField.get(connector));

        // Act: set a mock ExceptionHandler
        ExceptionHandler mockHandler = Mockito.mock(ExceptionHandler.class);
        connector.setExceptionHandler(mockHandler);

        // Assert: the private field now holds the mock instance
        Object fieldValue = handlerField.get(connector);
        assertSame("Exception handler should be the one that was set", mockHandler, fieldValue);
    }
}
