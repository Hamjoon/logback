package ch.qos.logback.core.model.processor;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * Tests for {@link ModelInterpretationContext#hasDependers(String)}.
 */
public class ModelInterpretationContext_hasDependers_25_SBTest {

    @Test
    public void testHasDependers() throws Exception {
        // Create the context instance
        ModelInterpretationContext mic = new ModelInterpretationContext();

        // Obtain the private List<DependencyDefinition> field
        Field listField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
        listField.setAccessible(true);

        // Prepare a list with a single DependencyDefinition whose dependee is "myDependee"
        Class<?> ddClass = Class.forName(
                "ch.qos.logback.core.model.processor.ModelInterpretationContext$DependencyDefinition");
        Object ddInstance = ddClass.getDeclaredConstructor().newInstance();

        // Set the public (or package‑private) field 'dependee' to the test value
        Field dependeeField = ddClass.getDeclaredField("dependee");
        dependeeField.setAccessible(true);
        dependeeField.set(ddInstance, "myDependee");

        // (optional) also set the 'dependent' field to avoid NPEs in other code paths
        try {
            Field dependentField = ddClass.getDeclaredField("dependent");
            dependentField.setAccessible(true);
            dependentField.set(ddInstance, "someDependent");
        } catch (NoSuchFieldException ignored) {
            // If the field does not exist, it's not needed for this test
        }

        // Insert the DependencyDefinition into the list
        List<Object> ddList = new ArrayList<>();
        ddList.add(ddInstance);
        listField.set(mic, ddList);

        // Positive case – the dependee is present
        assertTrue("hasDependers should return true for existing dependee", mic.hasDependers("myDependee"));

        // Negative case – a different name is not present
        assertFalse("hasDependers should return false for non‑existing dependee", mic.hasDependers("otherDependee"));

        // Edge case – null (the method creates an exception object but does not throw)
        assertFalse("hasDependers should return false for null argument", mic.hasDependers(null));

        // Edge case – empty/blank string
        assertFalse("hasDependers should return false for blank argument", mic.hasDependers("   "));
    }
}
