package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class SequenceNumberGeneratorModelHandler_postHandle_4_SBTest {

    @Test
    public void testPostHandle() throws Exception {
        // ----- arrange -------------------------------------------------------
        // Mock collaborators
        ModelInterpretationContext mic = mock(ModelInterpretationContext.class);
        Context context = mock(Context.class);
        SequenceNumberGenerator generator = mock(SequenceNumberGenerator.class);
        Model model = mock(Model.class); // the actual model is irrelevant for this test

        // Create the handler instance
        SequenceNumberGeneratorModelHandler handler = new SequenceNumberGeneratorModelHandler();

        // Use reflection to inject the mocked Context, the generator and set inError = false
        setField(handler, "context", context);
        setField(handler, "sequenceNumberGenerator", generator);
        setField(handler, "inError", false);

        // Mic should return the same generator that the handler holds
        when(mic.peekObject()).thenReturn(generator);

        // ----- act -----------------------------------------------------------
        handler.postHandle(mic, model);

        // ----- assert ---------------------------------------------------------
        // Verify that the object was popped from the stack
        verify(mic, times(1)).popObject();

        // Verify that the generator was registered with the context
        verify(context, times(1)).setSequenceNumberGenerator(generator);
    }

    /**
     * Helper that sets a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = null;
        Class<?> cls = target.getClass();
        // Walk the class hierarchy to find the field
        while (cls != null) {
            try {
                f = cls.getDeclaredField(fieldName);
                break;
            } catch (NoSuchFieldException e) {
                cls = cls.getSuperclass();
            }
        }
        if (f == null) {
            throw new IllegalArgumentException("Field '" + fieldName + "' not found on " + target.getClass());
        }
        f.setAccessible(true);
        f.set(target, value);
    }
}
