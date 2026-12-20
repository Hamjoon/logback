package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class ModelInterpretationContext_markStartOfNamedDependee_24_STest {

    /**
     * This test verifies that {@link ModelInterpretationContext#markStartOfNamedDependee(String)}
     * correctly tracks the number of times a named dependee is started.
     *
     * <p>The original test accessed a field called {@code namedDependeeStack} which no longer
     * exists in recent Logback versions.  The implementation now stores the counters in a
     * {@code Map<String,Integer>}.  To keep the test robust against future refactorings we
     * locate the first {@code Map<String,Integer>} field via reflection instead of relying on
     * a concrete field name.</p>
     */
    @Test
    public void testMarkStartOfNamedDependee() throws Exception {
        // Arrange – create a fresh ModelInterpretationContext with a simple Context implementation
        Context context = new ContextBase();
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Act – mark the start of a named dependee for the first time
        mic.markStartOfNamedDependee("myDep");

        // Use reflection to obtain the internal map that tracks start counts.
        // The exact field name may vary between Logback versions, so we look for the first
        // Map<String,Integer> field.
        Field countMapField = findMapField(ModelInterpretationContext.class);
        assertNotNull("Could not locate a Map<String,Integer> field in ModelInterpretationContext", countMapField);
        countMapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, Integer> namedDependeeCountMap = (Map<String, Integer>) countMapField.get(mic);

        // Assert – the map should contain the entry with a count of 1
        assertNotNull("namedDependeeCountMap should not be null", namedDependeeCountMap);
        assertEquals("Count for 'myDep' should be 1 after first markStart",
                Integer.valueOf(1), namedDependeeCountMap.get("myDep"));

        // Act – mark the start of the same named dependee a second time
        mic.markStartOfNamedDependee("myDep");

        // Assert – the count should have been incremented to 2
        assertEquals("Count for 'myDep' should be 2 after second markStart",
                Integer.valueOf(2), namedDependeeCountMap.get("myDep"));
    }

    /**
     * Finds the first declared field of the given class (or its super‑classes) whose type
     * is assignable to {@code Map<String,Integer>}.  The generic type parameters are not
     * retained at runtime, so we only check the raw type.
     *
     * @param clazz the class to inspect
     * @return the {@code Field} representing the map, or {@code null} if none is found
     */
    private static Field findMapField(Class<?> clazz) {
        Class<?> current = clazz;
        while (current != null) {
            for (Field f : current.getDeclaredFields()) {
                if (Map.class.isAssignableFrom(f.getType())) {
                    return f;
                }
            }
            current = current.getSuperclass();
        }
        return null;
    }
}
