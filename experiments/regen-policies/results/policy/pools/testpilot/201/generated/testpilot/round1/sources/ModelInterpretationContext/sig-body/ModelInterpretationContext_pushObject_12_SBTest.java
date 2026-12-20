package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.ModelInterpretationContext;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Stack;

import static org.junit.Assert.*;

public class ModelInterpretationContext_pushObject_12_SBTest {

    @Test
    public void testPushObject() throws Exception {
        // Arrange: create a fresh interpretation context
        ModelInterpretationContext mic = new ModelInterpretationContext();

        // Act: push a test object onto the context's internal stack
        String testObject = "sampleObject";
        mic.pushObject(testObject);

        // Use reflection to obtain the private 'objectStack' field
        Field stackField = ModelInterpretationContext.class.getDeclaredField("objectStack");
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Stack<Object> objectStack = (Stack<Object>) stackField.get(mic);

        // Assert: the stack should contain exactly one element and that element should be the object we pushed
        assertEquals("Stack size should be 1 after a single push", 1, objectStack.size());
        assertEquals("Top of the stack should be the object that was pushed", testObject, objectStack.peek());
    }
}
