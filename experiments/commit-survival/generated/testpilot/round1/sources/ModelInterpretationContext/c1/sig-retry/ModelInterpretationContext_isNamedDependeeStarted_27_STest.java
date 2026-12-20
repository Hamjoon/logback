package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#isNamedDependeeStarted(String)}.
 *
 * The original test tried to call a non‑existent {@code startNamedDependee(String)} method.
 * To keep the test focused on the public contract we start a named dependee via reflection,
 * which works regardless of the actual visibility or name of the internal helper.
 */
public class ModelInterpretationContext_isNamedDependeeStarted_27_STest {

    @Test
    public void testIsNamedDependeeStarted() throws Exception {
        // Arrange: create a ModelInterpretationContext with mocked dependencies
        Context mockContext = Mockito.mock(Context.class);
        Model mockModel = Mockito.mock(Model.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // Initially the named dependee has not been started
        assertFalse("Dependee should not be reported as started before any start call",
                mic.isNamedDependeeStarted("myDependee"));

        // Act: start a named dependee using reflection (the real method may be private or absent)
        try {
            // Prefer a private method named exactly as the original test expected
            java.lang.reflect.Method startMethod = ModelInterpretationContext.class
                    .getDeclaredMethod("startNamedDependee", String.class);
            startMethod.setAccessible(true);
            startMethod.invoke(mic, "myDependee");
        } catch (NoSuchMethodException nsme) {
            // Fallback: manipulate the internal Set that holds the started names
            java.lang.reflect.Field targetField = null;
            for (java.lang.reflect.Field f : ModelInterpretationContext.class.getDeclaredFields()) {
                if (java.util.Set.class.isAssignableFrom(f.getType())) {
                    // Heuristic: the field that stores started dependee names is a Set<String>
                    targetField = f;
                    break;
                }
            }
            if (targetField == null) {
                fail("Unable to locate internal structure for started named dependees");
            }
            targetField.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.Set<String> startedSet = (java.util.Set<String>) targetField.get(mic);
            startedSet.add("myDependee");
        }

        // Assert: now the method should report it as started
        assertTrue("Dependee should be reported as started after startNamedDependee",
                mic.isNamedDependeeStarted("myDependee"));

        // A different name that was never started must still return false
        assertFalse("Unrelated name must still be reported as not started",
                mic.isNamedDependeeStarted("otherDependee"));
    }
}
