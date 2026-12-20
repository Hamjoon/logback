package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ShutdownHookModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create a mock for the required Context parameter
        Context mockContext = Mockito.mock(Context.class);

        // Use reflection to obtain the static factory method without referencing
        // ModelInterpretationContext (which may not be present in the classpath).
        Method makeInstanceMethod = ShutdownHookModelHandler.class
                .getDeclaredMethod("makeInstance", Context.class, Object.class);
        makeInstanceMethod.setAccessible(true);

        // Act: invoke the static factory method, passing null for the second argument
        // (the actual ModelInterpretationContext instance is not needed for this test).
        Object handlerObj = makeInstanceMethod.invoke(null, mockContext, null);
        assertNotNull("makeInstance should not return null", handlerObj);
        assertTrue("Returned handler should be an instance of ShutdownHookModelHandler",
                handlerObj instanceof ShutdownHookModelHandler);

        // Additionally verify that the handler retained the supplied Context.
        // The 'context' field is protected in ModelHandlerBase, so we access it via reflection.
        Field contextField = ModelHandlerBase.class.getDeclaredField("context");
        contextField.setAccessible(true);
        Object storedContext = contextField.get(handlerObj);
        assertSame("Handler should store the Context passed to makeInstance",
                mockContext, storedContext);
    }
}
