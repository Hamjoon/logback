package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ModelInterpretationContext_isNamedDependeeStarted_25_SBTest {

    @Test
    public void testIsNamedDependeeStarted() throws Exception {
        // Create a Context instance required by the ModelInterpretationContext constructor.
        Context context = new ContextBase();

        // Initialise ModelInterpretationContext with the required Context.
        ModelInterpretationContext mic = new ModelInterpretationContext(context);

        // Initially the set of started dependees should be empty.
        assertFalse("Dependee should not be reported as started before any addition",
                mic.isNamedDependeeStarted("myDependee"));

        // Use reflection to obtain the private Set<String> startedDependees field.
        Field startedDependeesField = ModelInterpretationContext.class.getDeclaredField("startedDependees");
        startedDependeesField.setAccessible(true);

        // Initialise the field with a mutable Set if it is null (defensive).
        @SuppressWarnings("unchecked")
        Set<String> startedDependees = (Set<String>) startedDependeesField.get(mic);
        if (startedDependees == null) {
            startedDependees = new HashSet<>();
            startedDependeesField.set(mic, startedDependees);
        }

        // Add a known name to the set.
        startedDependees.add("myDependee");

        // Now the method should return true for the added name.
        assertTrue("Dependee should be reported as started after being added to the set",
                mic.isNamedDependeeStarted("myDependee"));

        // And it should still return false for a different name.
        assertFalse("Different dependees should not be reported as started",
                mic.isNamedDependeeStarted("otherDependee"));
    }
}
