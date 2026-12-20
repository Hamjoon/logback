package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.ArrayList;
import java.util.List;
import java.lang.reflect.Field;
import java.lang.reflect.Constructor;

/**
 * Tests for {@link ModelInterpretationContext#hasDependers(String)}.
 */
public class ModelInterpretationContext_hasDependers_23_SBTest {

    @Test
    public void testHasDependers() throws Exception {
        // Create a minimal Context required by the ModelInterpretationContext constructor
        Context ctxBase = new ContextBase();

        // Construct the ModelInterpretationContext with the required Context argument
        ModelInterpretationContext ctx = new ModelInterpretationContext(ctxBase);

        // Prepare a DependencyDefinition instance (inner class) with dependee = "foo"
        Class<?> ddClass = Class.forName(
                "ch.qos.logback.core.model.processor.ModelInterpretationContext$DependencyDefinition");
        Constructor<?> ctor = ddClass.getDeclaredConstructor(String.class, String.class);
        ctor.setAccessible(true);
        Object ddInstance = ctor.newInstance("foo", "bar");

        // Inject the DependencyDefinition into the private list field
        Field listField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        List<Object> depList = (List<Object>) listField.get(ctx);
        if (depList == null) {
            depList = new ArrayList<>();
            listField.set(ctx, depList);
        }
        depList.add(ddInstance);

        // Positive case – the dependee name is present
        assertTrue("hasDependers should return true when the dependee is registered",
                ctx.hasDependers("foo"));

        // Negative case – a different name is not present
        assertFalse("hasDependers should return false for an unknown dependee",
                ctx.hasDependers("unknown"));

        // Null argument – according to the current implementation it does NOT throw,
        // it simply returns false
        assertFalse("hasDependers should return false for null argument",
                ctx.hasDependers(null));

        // Empty/blank argument – also returns false (no exception is thrown)
        assertFalse("hasDependers should return false for empty string",
                ctx.hasDependers(""));
        assertFalse("hasDependers should return false for whitespace-only string",
                ctx.hasDependers("   "));
    }
}
