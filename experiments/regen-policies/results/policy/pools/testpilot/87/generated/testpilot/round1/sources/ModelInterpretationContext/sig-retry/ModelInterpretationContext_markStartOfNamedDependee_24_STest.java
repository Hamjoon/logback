package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Deque;

import static org.junit.Assert.*;

public class ModelInterpretationContext_markStartOfNamedDependee_24_STest {

    @Test
    public void testMarkStartOfNamedDependee() throws Exception {
        // Arrange: create a fresh ModelInterpretationContext with a dummy Context
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());

        // The internal stack field name has changed across Logback versions.
        // Try the historic name first, then fall back to the current one.
        Field stackField;
        try {
            stackField = ModelInterpretationContext.class.getDeclaredField("namedDependees");
        } catch (NoSuchFieldException e) {
            // In newer Logback releases the field is called "namedDependeesStack"
            stackField = ModelInterpretationContext.class.getDeclaredField("namedDependeesStack");
        }
        stackField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Deque<String> stack = (Deque<String>) stackField.get(mic);

        // Pre‑condition: the stack should be empty
        assertTrue("Stack should be empty before the call", stack.isEmpty());

        // Act: mark the start of a named dependee
        String dependeeName = "myDependee";
        mic.markStartOfNamedDependee(dependeeName);

        // Assert: the stack now contains exactly one element – the name we just added
        assertEquals("Stack should contain exactly one element after the call", 1, stack.size());
        assertEquals("Top of the stack should be the name passed to markStartOfNamedDependee",
                dependeeName, stack.peek());
    }
}
