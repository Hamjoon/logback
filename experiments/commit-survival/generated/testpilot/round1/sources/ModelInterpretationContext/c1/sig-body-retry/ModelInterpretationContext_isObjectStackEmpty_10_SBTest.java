package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.PropertyContainer;   // <-- added import
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Stack;
import static org.mockito.Mockito.*;

public class ModelInterpretationContext_isObjectStackEmpty_10_SBTest {

    @Test
    public void testIsObjectStackEmpty() throws Exception {
        // Mock all required collaborators
        Context mockContext = mock(Context.class);
        Model mockModel = mock(Model.class);
        PropertyContainer mockPropertyContainer = mock(PropertyContainer.class);
        BeanDescriptionCache mockBeanCache = mock(BeanDescriptionCache.class);
        DefaultNestedComponentRegistry mockRegistry = mock(DefaultNestedComponentRegistry.class);

        // Create the interpretation context
        ModelInterpretationContext mic = new ModelInterpretationContext(
                mockContext,
                mockModel,
                mockPropertyContainer,
                mockBeanCache,
                mockRegistry
        );

        // Initially the object stack must be empty
        assertTrue("Object stack should be empty right after construction", mic.isObjectStackEmpty());

        // Use reflection to obtain the private Stack field and push a dummy object
        Field stackField = ModelInterpretationContext.class.getDeclaredField("objectStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Object> objectStack = (Stack<Object>) stackField.get(mic);
        objectStack.push(new Object());

        // Now the stack is not empty
        assertFalse("Object stack should report non‑empty after a push", mic.isObjectStackEmpty());

        // Clean up: pop the object to avoid side effects for other tests
        objectStack.pop();
        assertTrue("Object stack should be empty again after pop", mic.isObjectStackEmpty());
    }
}
