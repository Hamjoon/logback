package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collection;
import java.util.Set;

import static org.junit.Assert.*;

public class ModelInterpretationContext_isNamedDependeeStarted_25_SBTest {

    @Test
    public void testIsNamedDependeeStarted() throws Exception {
        // Arrange: create a ModelInterpretationContext with a mocked Context
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // Use reflection to obtain the private collection that stores started dependees.
        // The actual field type in the current implementation is a List, but the
        // semantics are the same as a Set for the purpose of this test (contains).
        Field startedDependeesField = ModelInterpretationContext.class.getDeclaredField("startedDependees");
        startedDependeesField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Collection<String> startedDependees = (Collection<String>) startedDependeesField.get(mic);

        // Act: add a known dependee name to the collection
        String knownDependee = "myDependee";
        startedDependees.add(knownDependee);

        // Assert: the method should return true for the added name
        assertTrue(
                "Expected isNamedDependeeStarted to return true for a started dependee",
                mic.isNamedDependeeStarted(knownDependee)
        );

        // Assert: the method should return false for a name that was not added
        assertFalse(
                "Expected isNamedDependeeStarted to return false for a non‑started dependee",
                mic.isNamedDependeeStarted("unknownDependee")
        );
    }
}
