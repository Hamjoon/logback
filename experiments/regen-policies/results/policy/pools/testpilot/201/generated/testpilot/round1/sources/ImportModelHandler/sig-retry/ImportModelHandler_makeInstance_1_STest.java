package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.processor.ImportModelHandler;
import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImportModelHandler_makeInstance_1_STest {

    /**
     * Helper that walks the class hierarchy until it finds a declared field with the given name.
     */
    private static Field findDeclaredField(Class<?> startClass, String fieldName) throws NoSuchFieldException {
        Class<?> clazz = startClass;
        while (clazz != null) {
            try {
                Field f = clazz.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f;
            } catch (NoSuchFieldException e) {
                // try the superclass
                clazz = clazz.getSuperclass();
            }
        }
        throw new NoSuchFieldException("Field '" + fieldName + "' not found in class hierarchy of " + startClass);
    }

    @Test
    public void testMakeInstance() throws Exception {
        // arrange – create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // act – invoke the static factory method
        ModelHandlerBase handler = ImportModelHandler.makeInstance(mockContext, mockIc);

        // assert – the returned object must be a non‑null ImportModelHandler
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be an ImportModelHandler",
                handler instanceof ImportModelHandler);

        // assert – the internal fields must hold the arguments we passed
        // (the fields are private and live in the superclass, so we locate them via reflection)
        Field contextField = findDeclaredField(handler.getClass(), "context");
        Object actualContext = contextField.get(handler);
        assertSame("Handler should store the supplied Context", mockContext, actualContext);

        Field icField = findDeclaredField(handler.getClass(), "interpretationContext");
        Object actualIc = icField.get(handler);
        assertSame("Handler should store the supplied ModelInterpretationContext",
                mockIc, actualIc);
    }
}
