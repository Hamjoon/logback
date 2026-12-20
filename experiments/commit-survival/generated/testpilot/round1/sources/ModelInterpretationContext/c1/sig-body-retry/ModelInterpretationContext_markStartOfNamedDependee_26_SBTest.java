package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Collection;

import static org.junit.Assert.*;

public class ModelInterpretationContext_markStartOfNamedDependee_26_SBTest {

    @Test
    public void testMarkStartOfNamedDependee() throws Exception {
        // Arrange: create a fresh context instance using a concrete Context implementation
        ModelInterpretationContext mic = new ModelInterpretationContext(new ContextBase());

        // Use reflection to obtain the private collection that stores started dependees
        Field startedDependeesField = ModelInterpretationContext.class.getDeclaredField("startedDependees");
        startedDependeesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<String> startedDependees = (Collection<String>) startedDependeesField.get(mic);

        // Pre‑condition: the collection should be empty
        assertTrue("startedDependees should be empty before the call", startedDependees.isEmpty());

        // Act: mark the start of a named dependee
        String dependeeName = "myDependee";
        mic.markStartOfNamedDependee(dependeeName);

        // Assert: the collection now contains the name we added
        assertTrue("startedDependees should contain the added name", startedDependees.contains(dependeeName));
        // Also verify that the collection size is exactly 1 (no duplicates added)
        assertEquals("startedDependees should contain exactly one element", 1, startedDependees.size());

        // Act again with the same name to ensure idempotence (if the underlying collection is a Set)
        mic.markStartOfNamedDependee(dependeeName);
        // The size should still be 1 for a Set, but we don't make assumptions about the concrete type;
        // we only assert that the name is still present.
        assertTrue("startedDependees should still contain the name after a second call", startedDependees.contains(dependeeName));
    }
}
