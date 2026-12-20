package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class AppenderModelHandler_makeInstance_1_SBTest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create a mock Context (the other argument is not needed for the test)
        Context mockContext = org.mockito.Mockito.mock(Context.class);

        // Act: locate the static factory method via reflection (avoids the missing class import)
        Method makeInstanceMethod = null;
        for (Method m : AppenderModelHandler.class.getDeclaredMethods()) {
            if ("makeInstance".equals(m.getName()) && m.getParameterCount() == 2) {
                makeInstanceMethod = m;
                break;
            }
        }
        assertNotNull("AppenderModelHandler should have a makeInstance method with two parameters", makeInstanceMethod);
        makeInstanceMethod.setAccessible(true);

        // The second argument (ModelInterpretationContext) is not used in the current test,
        // so we pass null to avoid needing the actual class.
        Object handler = makeInstanceMethod.invoke(null, mockContext, null);

        // Assert: a non‑null handler of the correct type is returned
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned object should be an AppenderModelHandler",
                handler instanceof AppenderModelHandler);

        // Assert: the handler holds the same Context that was supplied
        // The 'context' field is declared in ModelHandlerBase (the superclass)
        Field contextField = AppenderModelHandler.class.getSuperclass()
                .getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Handler's context should be the one passed to makeInstance",
                mockContext, actualContext);
    }
}
