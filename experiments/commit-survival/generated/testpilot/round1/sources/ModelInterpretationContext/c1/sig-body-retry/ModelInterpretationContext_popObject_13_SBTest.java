package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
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
        //    The class does not have a no‑arg constructor; we must supply a
        //    Context (the simplest implementation is ContextBase).
        // -----------------------------------------------------------------
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // -----------------------------------------------------------------
        // 2. Obtain the private field `objectStack` via reflection.
        //    The constructor already initialises it, but we still fetch it
        //    to be able to inspect its size after each operation.
        // -----------------------------------------------------------------
        Field stackField = ModelInterpretationContext.class.getDeclaredField("objectStack");
        stackField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Stack<Object> stack = (Stack<Object>) stackField.get(mic);
        // Defensive: if for some reason the field is null, create a new Stack.
        if (stack == null) {
            stack = new Stack<>();
            stackField.set(mic, stack);
        }

        // -----------------------------------------------------------------
        // 3. Push known elements onto the stack.
        // -----------------------------------------------------------------
        stack.push("first");
        stack.push("second");

        // -----------------------------------------------------------------
        // 4. Verify that popObject returns the top element and removes it.
        // -----------------------------------------------------------------
        Object popped = mic.popObject();
        assertEquals("second", popped);
        assertEquals(1, stack.size());

        // -----------------------------------------------------------------
        // 5. Pop the remaining element and verify the stack becomes empty.
        // -----------------------------------------------------------------
        Object secondPop = mic.popObject();
        assertEquals("first", secondPop);
        assertTrue(stack.isEmpty());

        // -----------------------------------------------------------------
        // 6. Ensure that popping from an empty stack throws EmptyStackException.
        // -----------------------------------------------------------------
        try {
            mic.popObject();
            fail("Expected EmptyStackException when popping from an empty stack");
        } catch (EmptyStackException e) {
            // Expected exception
        }
    }
}
