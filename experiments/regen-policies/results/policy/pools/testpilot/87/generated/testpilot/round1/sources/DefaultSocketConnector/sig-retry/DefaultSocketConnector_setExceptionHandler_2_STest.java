package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.InetAddress;

/**
 * Tests for {@link DefaultSocketConnector#setExceptionHandler(ch.qos.logback.core.net.ExceptionHandler)}.
 */
public class DefaultSocketConnector_setExceptionHandler_2_STest {

    @Test
    public void testSetExceptionHandler() throws Exception {
        // Arrange: create a connector with a suitable constructor and a mock ExceptionHandler
        InetAddress address = InetAddress.getByName("127.0.0.1");
        int port = 0; // dummy port; the connector will not actually open a socket in this test
        DelayStrategy delayStrategy = new FixedDelay(0L);
        DefaultSocketConnector connector = new DefaultSocketConnector(address, port, delayStrategy);

        ExceptionHandler mockHandler = Mockito.mock(ExceptionHandler.class);

        // Act: set the exception handler
        connector.setExceptionHandler(mockHandler);

        // Assert: the private field "exceptionHandler" now references the mock we set
        Field handlerField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        handlerField.setAccessible(true);
        Object fieldValue = handlerField.get(connector);
        assertSame("ExceptionHandler should be set to the mock instance", mockHandler, fieldValue);
    }
}
