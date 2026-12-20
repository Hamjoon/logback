package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.spi.PropertyContainer;
import org.junit.Test;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

import static org.junit.Assert.*;

public class ModelInterpretationContext_isNamedDependeeStarted_27_SBTest {

    @Test
    public void testIsNamedDependeeStarted() throws Exception {
        // Create a ModelInterpretationContext instance. The constructor in Logback accepts
        // (Context, Model, PropertyContainer). Passing nulls is safe for this test because
        // the method under test does not depend on them.
        ModelInterpretationContext mic = new ModelInterpretationContext(
                (Context) null,
                (Model) null,
                (PropertyContainer) null
        );

        // Use reflection to obtain the private Set<String> startedDependees field.
        Field startedDependeesField = ModelInterpretationContext.class.getDeclaredField("startedDependees");
        startedDependeesField.setAccessible(true);

        // Initialise the field with a mutable Set if it is null (some Logback versions lazily
        // create the set).
        @SuppressWarnings("unchecked")
        Set<String> startedDependees = (Set<String>) startedDependeesField.get(mic);
        if (startedDependees == null) {
            startedDependees = new HashSet<>();
            startedDependeesField.set(mic, startedDependees);
        }

        // Add a known dependee name.
        String knownDependee = "myDependee";
        startedDependees.add(knownDependee);

        // Verify that the method returns true for the added name.
        assertTrue("Expected true for a started dependee", mic.isNamedDependeeStarted(knownDependee));

        // Verify that the method returns false for a name that was not added.
        assertFalse("Expected false for a non‑started dependee", mic.isNamedDependeeStarted("otherDependee"));

        // Verify that a null argument is safely handled (should return false, not throw).
        assertFalse("Expected false for null argument", mic.isNamedDependeeStarted(null));
    }
}
