package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link DefaultSocketConnector#setExceptionHandler(ch.qos.logback.core.net.ExceptionHandler)}.
 */
public class DefaultSocketConnector_setExceptionHandler_2_STest {

    @Test
    public void testSetExceptionHandler() throws Exception {
        // Arrange: create a connector and a mock ExceptionHandler
        DefaultSocketConnector connector = new DefaultSocketConnector();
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
