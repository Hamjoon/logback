package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

public class ModelInterpretationContext_pushObject_12_SBTest {

    @Test
    public void testPushObject() throws Exception {
        // Arrange: create a ModelInterpretationContext with a simple Context implementation
        ContextBase context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Act: push a test object onto the context
        String testObject = "testObject";
        mic.pushObject(testObject);

        // Assert: use reflection to inspect the private objectStack field
        Field stackField = ModelInterpretationContext.class.getDeclaredField("objectStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Object> objectStack = (Stack<Object>) stackField.get(mic);

        assertEquals("Stack size should be 1 after a single push", 1, objectStack.size());
        assertSame("The object on top of the stack should be the one that was pushed",
                testObject, objectStack.peek());
    }
}
