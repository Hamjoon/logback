package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class DefineModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create a mock Context (the other argument will be passed as null
        // because we don't have the ModelInterpretationContext class on the class‑path)
        Context mockContext = Mockito.mock(Context.class);

        // Act: locate the static factory method via reflection and invoke it
        Method makeInstanceMethod = null;
        for (Method m : DefineModelHandler.class.getDeclaredMethods()) {
            if (m.getName().equals("makeInstance") && m.getParameterCount() == 2) {
                makeInstanceMethod = m;
                break;
            }
        }
        assertNotNull("DefineModelHandler should have a makeInstance method with two parameters", makeInstanceMethod);
        // the method is static, so the first argument (instance) is null
        Object handler = makeInstanceMethod.invoke(null, mockContext, null);

        // Assert: the returned object is not null and of the correct type
        assertNotNull("Handler should not be null", handler);
        assertTrue("Handler should be an instance of DefineModelHandler",
                handler instanceof DefineModelHandler);
        assertTrue("Handler should implement LifeCycle",
                handler instanceof LifeCycle);

        // Use reflection to verify that the internal 'context' field was set correctly
        Field contextField = DefineModelHandler.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("The internal context should be the one supplied to makeInstance",
                mockContext, actualContext);
    }
}
