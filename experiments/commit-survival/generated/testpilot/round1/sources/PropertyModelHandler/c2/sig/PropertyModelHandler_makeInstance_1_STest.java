package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.action.ActionUtil;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ModelUtil;
import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.pattern.util.RegularEscapeUtil;
import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class PropertyModelHandler_makeInstance_1_STest {

    @Test
    public void testMakeInstance() throws Exception {
        // Arrange: create mocks for the required arguments
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mockIc = Mockito.mock(ModelInterpretationContext.class);

        // Act: invoke the static factory method
        ModelHandlerBase handler = PropertyModelHandler.makeInstance(mockContext, mockIc);

        // Assert: basic contract – non‑null and of the expected concrete type
        assertNotNull("makeInstance should not return null", handler);
        assertTrue("Returned handler should be a PropertyModelHandler",
                handler instanceof PropertyModelHandler);

        // Assert: the handler should retain the supplied Context and ModelInterpretationContext.
        // These fields are defined in the superclass ModelHandlerBase; we reach them via reflection.
        Class<?> superClass = handler.getClass().getSuperclass();

        // Context field
        Field contextField = superClass.getDeclaredField("context");
        contextField.setAccessible(true);
        Object actualContext = contextField.get(handler);
        assertSame("Handler's Context should be the one supplied to makeInstance",
                mockContext, actualContext);

        // ModelInterpretationContext field – name may be 'ic' or 'modelInterpretationContext'.
        Field icField;
        try {
            icField = superClass.getDeclaredField("ic");
        } catch (NoSuchFieldException e) {
            icField = superClass.getDeclaredField("modelInterpretationContext");
        }
        icField.setAccessible(true);
        Object actualIc = icField.get(handler);
        assertSame("Handler's ModelInterpretationContext should be the one supplied to makeInstance",
                mockIc, actualIc);
    }
}
