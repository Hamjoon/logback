package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Deque;
import java.util.Stack;

import static org.junit.Assert.*;

public class ModelInterpretationContext_pushModel_5_SBTest {

    @Test
    public void testPushModel() throws Exception {
        // Arrange: create a mock Context and the object under test
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Use reflection to obtain the private modelStack field
        Field stackField = ModelInterpretationContext.class.getDeclaredField("modelStack");
        stackField.setAccessible(true);
        Object stackObj = stackField.get(mic);

        // Verify the stack is initially empty
        int initialSize = getSize(stackObj);
        assertEquals("Model stack should be empty before push", 0, initialSize);

        // Act: push a mock Model onto the stack
        Model mockModel = Mockito.mock(Model.class);
        mic.pushModel(mockModel);

        // Assert: the stack now contains exactly the pushed model at the top
        int afterPushSize = getSize(stackObj);
        assertEquals("Model stack should contain one element after push", 1, afterPushSize);
        Object top = peek(stackObj);
        assertSame("The model on top of the stack should be the one that was pushed",
                mockModel, top);
    }

    /**
     * Returns the size of the underlying stack/collection using reflection.
     */
    private int getSize(Object stackObj) throws Exception {
        // Deque has size()
        if (stackObj instanceof Deque) {
            return ((Deque<?>) stackObj).size();
        }
        // java.util.Stack also has size()
        if (stackObj instanceof Stack) {
            return ((Stack<?>) stackObj).size();
        }
        // Fallback: invoke size() via reflection
        return (int) stackObj.getClass().getMethod("size").invoke(stackObj);
    }

    /**
     * Returns the element at the top of the stack using the appropriate method.
     */
    private Object peek(Object stackObj) throws Exception {
        if (stackObj instanceof Deque) {
            return ((Deque<?>) stackObj).peek();
        }
        if (stackObj instanceof Stack) {
            return ((Stack<?>) stackObj).peek();
        }
        // Fallback: invoke peek() via reflection (some implementations may use element() or get(0))
        try {
            return stackObj.getClass().getMethod("peek").invoke(stackObj);
        } catch (NoSuchMethodException e) {
            // Try element()
            return stackObj.getClass().getMethod("element").invoke(stackObj);
        }
    }
}
