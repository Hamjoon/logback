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
public class DefaultSocketConnector_setExceptionHandler_2_SDTest {

    @Test
    public void testSetExceptionHandler() throws Exception {
        // Arrange – create a connector with a dummy address and a simple delay strategy
        InetAddress dummyAddress = InetAddress.getByName("localhost");
        int dummyPort = 0;
        DelayStrategy delayStrategy = new FixedDelay(0);
        // Use the constructor that accepts (InetAddress, int, DelayStrategy)
        DefaultSocketConnector connector = new DefaultSocketConnector(dummyAddress, dummyPort, delayStrategy);

        // Create a mock ExceptionHandler
        ExceptionHandler mockHandler = Mockito.mock(ExceptionHandler.class);

        // Act – set the mock handler
        connector.setExceptionHandler(mockHandler);

        // Assert – the private field "exceptionHandler" now references the mock
        Field handlerField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        handlerField.setAccessible(true);
        Object fieldValue = handlerField.get(connector);
        assertSame("ExceptionHandler should be set to the mock instance", mockHandler, fieldValue);
    }
}
