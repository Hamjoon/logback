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
 * Tests for {@link DefaultSocketConnector#setExceptionHandler(ExceptionHandler)}.
 */
public class DefaultSocketConnector_setExceptionHandler_2_SBDTest {

    @Test
    public void testSetExceptionHandler() throws Exception {
        // Arrange: create a connector with dummy parameters and a mock exception handler
        InetAddress dummyAddress = InetAddress.getByName("127.0.0.1");
        // use the 4‑argument constructor (address, port, reconnectionDelay, connectionTimeout)
        DefaultSocketConnector connector = new DefaultSocketConnector(dummyAddress, 0, 0L, 0L);
        ExceptionHandler mockHandler = Mockito.mock(ExceptionHandler.class);

        // Act: set the exception handler
        connector.setExceptionHandler(mockHandler);

        // Assert: the private field "exceptionHandler" now holds the mock instance
        Field handlerField = DefaultSocketConnector.class.getDeclaredField("exceptionHandler");
        handlerField.setAccessible(true);
        Object fieldValue = handlerField.get(connector);

        assertSame(
                "The exception handler set via setExceptionHandler should be stored internally",
                mockHandler,
                fieldValue
        );
    }
}
