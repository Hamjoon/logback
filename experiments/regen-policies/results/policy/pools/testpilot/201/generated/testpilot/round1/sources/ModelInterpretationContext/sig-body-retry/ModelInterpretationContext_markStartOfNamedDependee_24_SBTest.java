package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Set;

/**
 * Tests for {@link ModelInterpretationContext#markStartOfNamedDependee(String)}.
 */
public class ModelInterpretationContext_markStartOfNamedDependee_24_SBTest {

    @Test
    public void testMarkStartOfNamedDependee() throws Exception {
        // Arrange: create a minimal Context and a ModelInterpretationContext instance.
        Context context = new ContextBase();
        // Use the constructor that accepts a Context (the only public constructor).
        ModelInterpretationContext mic = new ModelInterpretationContext(context);
        // The constructor already sets the context, but calling setContext again does no harm.
        mic.setContext(context);

        // Use reflection to obtain the private 'startedDependees' field.
        Field startedDependeesField = ModelInterpretationContext.class.getDeclaredField("startedDependees");
        startedDependeesField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Set<String> startedDependees = (Set<String>) startedDependeesField.get(mic);
        // The set should be initially empty.
        assertTrue("startedDependees should be empty before any call", startedDependees.isEmpty());

        // Act: mark the start of a named dependee.
        String dependeeName = "myDependee";
        mic.markStartOfNamedDependee(dependeeName);

        // Assert: the name has been added to the internal set.
        assertTrue("startedDependees should contain the name after markStartOfNamedDependee",
                startedDependees.contains(dependeeName));

        // Also verify that the set size is exactly 1 (no duplicates on a second call with same name).
        mic.markStartOfNamedDependee(dependeeName);
        assertEquals("startedDependees should still contain only one entry for the same name",
                1, startedDependees.size());
    }
}
