package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.spi.DefaultNestedComponentRegistry;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.EmptyStackException;
import java.util.Stack;

import static org.junit.Assert.*;

public class ModelInterpretationContext_popObject_13_SBTest {

    @Test
    public void testPopObject() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a ModelInterpretationContext instance.
        //    The class provides a public no‑arg constructor in the current
        //    Logback version, which is sufficient for this test.
        // -----------------------------------------------------------------
        ModelInterpretationContext mic = new ModelInterpretationContext();

        // -----------------------------------------------------------------
        // 2. Prepare a Stack with known elements and inject it into the
        //    private field `objectStack` using reflection.
        // -----------------------------------------------------------------
        Field stackField = ModelInterpretationContext.class.getDeclaredField("objectStack");
        stackField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Stack<Object> stack = (Stack<Object>) stackField.get(mic);
        if (stack == null) {
            // If the field is not initialised by the constructor, create one.
            stack = new Stack<>();
            stackField.set(mic, stack);
        }

        stack.push("first");
        stack.push("second");

        // -----------------------------------------------------------------
        // 3. Verify that popObject returns the top element and removes it.
        // -----------------------------------------------------------------
        Object popped = mic.popObject();
        assertEquals("second", popped);
        assertEquals(1, stack.size());

        // -----------------------------------------------------------------
        // 4. Pop the remaining element and verify the stack becomes empty.
        // -----------------------------------------------------------------
        Object secondPop = mic.popObject();
        assertEquals("first", secondPop);
        assertTrue(stack.isEmpty());

        // -----------------------------------------------------------------
        // 5. Ensure that popping from an empty stack throws EmptyStackException.
        // -----------------------------------------------------------------
        try {
            mic.popObject();
            fail("Expected EmptyStackException when popping from an empty stack");
        } catch (EmptyStackException e) {
            // Expected exception
        }
    }
}
