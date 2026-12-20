package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Tests for {@link ModelInterpretationContext#hasDependers(String)}.
 */
public class ModelInterpretationContext_hasDependers_25_SBTest {

    @Test
    public void testHasDependers() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a suitable Context and the ModelInterpretationContext
        // -----------------------------------------------------------------
        Context ctx = new ContextBase();                     // a minimal concrete Context
        ModelInterpretationContext mic = new ModelInterpretationContext(ctx);

        // -----------------------------------------------------------------
        // 2. Obtain the private List<DependencyDefinition> field via reflection
        // -----------------------------------------------------------------
        Field listField = ModelInterpretationContext.class
                .getDeclaredField("dependencyDefinitionList");
        listField.setAccessible(true);

        // -----------------------------------------------------------------
        // 3. Create a DependencyDefinition instance and set its fields
        // -----------------------------------------------------------------
        Class<?> ddClass = Class.forName(
                "ch.qos.logback.core.model.processor.ModelInterpretationContext$DependencyDefinition");
        Object ddInstance = ddClass.getDeclaredConstructor().newInstance();

        // set 'dependee' to the test value
        Field dependeeField = ddClass.getDeclaredField("dependee");
        dependeeField.setAccessible(true);
        dependeeField.set(ddInstance, "myDependee");

        // set 'dependent' to avoid possible NPEs in other code paths
        try {
            Field dependentField = ddClass.getDeclaredField("dependent");
            dependentField.setAccessible(true);
            dependentField.set(ddInstance, "someDependent");
        } catch (NoSuchFieldException ignored) {
            // field may not exist – it's not required for this test
        }

        // -----------------------------------------------------------------
        // 4. Insert the DependencyDefinition into the list field
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        List<Object> ddList = new ArrayList<>();
        ddList.add(ddInstance);
        listField.set(mic, ddList);

        // -----------------------------------------------------------------
        // 5. Execute the assertions
        // -----------------------------------------------------------------
        // Positive case – the dependee is present
        assertTrue("hasDependers should return true for existing dependee",
                mic.hasDependers("myDependee"));

        // Negative case – a different name is not present
        assertFalse("hasDependers should return false for non‑existing dependee",
                mic.hasDependers("otherDependee"));

        // Edge case – null (the method creates an exception object but does not throw)
        assertFalse("hasDependers should return false for null argument",
                mic.hasDependers(null));

        // Edge case – empty/blank string
        assertFalse("hasDependers should return false for blank argument",
                mic.hasDependers("   "));
    }
}
