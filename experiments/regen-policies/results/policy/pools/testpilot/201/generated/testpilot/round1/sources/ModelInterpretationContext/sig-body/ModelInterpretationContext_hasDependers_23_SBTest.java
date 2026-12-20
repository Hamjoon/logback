package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;

/**
 * Tests for {@link ModelInterpretationContext#hasDependers(String)}.
 */
public class ModelInterpretationContext_hasDependers_23_SBTest {

    @Test
    public void testHasDependers() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a ModelInterpretationContext instance.
        // --------------------------------------------------------------------
        Context mockContext = org.mockito.Mockito.mock(Context.class);
        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext);

        // --------------------------------------------------------------------
        // Build a DependencyDefinition instance that matches "myDep".
        // --------------------------------------------------------------------
        // DependencyDefinition is a static inner class of ModelInterpretationContext.
        Class<?> ddClass = Class.forName(
                "ch.qos.logback.core.model.processor.ModelInterpretationContext$DependencyDefinition");
        Object ddInstance = ddClass.getDeclaredConstructor().newInstance();

        // Set the 'dependee' field to the name we will query.
        Field dependeeField = ddClass.getDeclaredField("dependee");
        dependeeField.setAccessible(true);
        dependeeField.set(ddInstance, "myDep");

        // (The 'dependent' field is not used by hasDependers, but we initialise it
        //  to avoid potential NPEs in other code paths.)
        Field dependentField = ddClass.getDeclaredField("dependent");
        dependentField.setAccessible(true);
        dependentField.set(ddInstance, "someOther");

        // --------------------------------------------------------------------
        // Inject the prepared DependencyDefinition into the private list.
        // --------------------------------------------------------------------
        Field listField = ModelInterpretationContext.class
                .getDeclaredField("dependencyDefinitionList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> depList = (List<Object>) listField.get(mic);
        if (depList == null) {
            depList = new ArrayList<>();
            listField.set(mic, depList);
        }
        depList.add(ddInstance);

        // --------------------------------------------------------------------
        // Verify the expected behaviour.
        // --------------------------------------------------------------------
        // 1. The exact dependee name should be reported as present.
        assertTrue("hasDependers should return true for a matching dependee name",
                mic.hasDependers("myDep"));

        // 2. A different name must not be reported.
        assertFalse("hasDependers should return false for a non‑matching name",
                mic.hasDependers("otherName"));

        // 3. Null and empty strings are not allowed by contract, but the
        //    implementation only creates an exception object without throwing it.
        //    Therefore the method should simply return false.
        assertFalse("hasDependers should return false for null argument",
                mic.hasDependers(null));
        assertFalse("hasDependers should return false for empty string argument",
                mic.hasDependers(""));
        assertFalse("hasDependers should return false for whitespace‑only argument",
                mic.hasDependers("   "));
    }
}
