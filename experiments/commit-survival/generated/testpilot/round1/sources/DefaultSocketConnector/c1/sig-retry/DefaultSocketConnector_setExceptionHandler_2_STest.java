package ch.qos.logback.core.net;

import ch.qos.logback.core.util.DelayStrategy;
import ch.qos.logback.core.util.FixedDelay;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.InetAddress;

import static org.junit.Assert.*;

public class DefaultSocketConnector_setExceptionHandler_2_STest {

    @Test
    public void testSetExceptionHandler() throws Exception {
        // Arrange: create a connector (host/port are irrelevant for this test)
        DelayStrategy delayStrategy = new FixedDelay(100);
        InetAddress localhost = InetAddress.getByName("localhost");
        DefaultSocketConnector connector = new DefaultSocketConnector(localhost, 0, delayStrategy);

        // Create a mock ExceptionHandler
        ExceptionHandler mockHandler = Mockito.mock(ExceptionHandler.class);

        // Act: set the exception handler
        connector.setExceptionHandler(mockHandler);

        // Assert: the private field that stores the handler now references the mock
        Field handlerField = null;
        Class<?> cls = connector.getClass();

        // The field may be declared in this class or a superclass; walk the hierarchy
        while (cls != null) {
            try {
                handlerField = cls.getDeclaredField("exceptionHandler");
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        assertNotNull("Could not locate 'exceptionHandler' field via reflection", handlerField);
        handlerField.setAccessible(true);
        Object actualHandler = handlerField.get(connector);
        assertSame("ExceptionHandler set via setExceptionHandler should be stored internally",
                mockHandler, actualHandler);
    }
}
