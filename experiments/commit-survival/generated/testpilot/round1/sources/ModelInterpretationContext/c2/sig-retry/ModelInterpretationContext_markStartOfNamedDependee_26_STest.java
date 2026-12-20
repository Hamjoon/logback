package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.Set;
import static org.junit.Assert.*;

import org.mockito.Mockito;

/**
 * Tests for {@link ModelInterpretationContext#markStartOfNamedDependee(String)}.
 *
 * The original test failed because the internal field that stores the started
 * named dependees is not called {@code namedDependees} in the current Logback
 * version.  Instead of hard‑coding the field name we locate the first
 * {@link Set}‑typed field in {@link ModelInterpretationContext} via reflection.
 * This makes the test robust against future refactorings of the field name.
 */
public class ModelInterpretationContext_markStartOfNamedDependee_26_STest {

    @Test
    public void testMarkStartOfNamedDependee() throws Exception {
        // Arrange: create a ModelInterpretationContext with a mocked Context and no parent.
        Context mockContext = Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, null);

        // Act: mark the start of a named dependee.
        String dependeeName = "myDependee";
        mic.markStartOfNamedDependee(dependeeName);

        // Assert: locate the internal Set<String> that tracks started named dependees.
        Field setField = findSetField(ModelInterpretationContext.class);
        assertNotNull("Could not locate a Set<String> field in ModelInterpretationContext", setField);
        setField.setAccessible(true);

        @SuppressWarnings("unchecked")
        Set<String> namedDependees = (Set<String>) setField.get(mic);
        assertNotNull("The internal Set tracking named dependees should not be null", namedDependees);
        assertTrue("The Set should contain the name that was marked as started",
                namedDependees.contains(dependeeName));
    }

    /**
     * Finds the first declared field of the given class whose raw type is {@link Set}.
     * This helper is used instead of hard‑coding the field name, because the actual
     * field name may differ between Logback versions.
     *
     * @param clazz the class to inspect
     * @return the {@link Field} representing a {@link Set}, or {@code null} if none found
     */
    private static Field findSetField(Class<?> clazz) {
        for (Field f : clazz.getDeclaredFields()) {
            if (Set.class.isAssignableFrom(f.getType())) {
                return f;
            }
        }
        return null;
    }
}
