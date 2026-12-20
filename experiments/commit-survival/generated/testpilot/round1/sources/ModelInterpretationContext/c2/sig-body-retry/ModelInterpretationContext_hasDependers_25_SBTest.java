package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import org.junit.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

public class ModelInterpretationContext_hasDependers_25_SBTest {

    @Test
    public void testHasDependers() throws Exception {
        // --------------------------------------------------------------------
        // 1. Create a ModelInterpretationContext instance via reflection.
        //    The class provides a constructor that takes a Context argument,
        //    not a public no‑arg constructor.
        // --------------------------------------------------------------------
        Constructor<ModelInterpretationContext> ctor =
                ModelInterpretationContext.class.getDeclaredConstructor(Context.class);
        ctor.setAccessible(true);
        Context ctx = new ContextBase();               // a minimal Context implementation
        ModelInterpretationContext mic = ctor.newInstance(ctx);

        // --------------------------------------------------------------------
        // 2. Create a DependencyDefinition instance (inner static class) and
        //    set its 'dependee' field to a known value ("myDep").
        // --------------------------------------------------------------------
        Class<?> ddClass = Class.forName(
                "ch.qos.logback.core.model.processor.ModelInterpretationContext$DependencyDefinition");
        Object ddInstance = ddClass.getDeclaredConstructor().newInstance();

        Field dependeeField = ddClass.getDeclaredField("dependee");
        dependeeField.setAccessible(true);
        dependeeField.set(ddInstance, "myDep");

        // --------------------------------------------------------------------
        // 3. Inject a list containing the above DependencyDefinition into the
        //    private 'dependencyDefinitionList' field of the context.
        // --------------------------------------------------------------------
        Field listField = ModelInterpretationContext.class.getDeclaredField("dependencyDefinitionList");
        listField.setAccessible(true);
        List<Object> depList = new ArrayList<>();
        depList.add(ddInstance);
        listField.set(mic, depList);

        // --------------------------------------------------------------------
        // 4. Verify the behaviour of hasDependers(String)
        // --------------------------------------------------------------------
        // a) Matching dependee name → true
        assertTrue("Expected true when dependee name matches an entry", mic.hasDependers("myDep"));

        // b) Non‑matching name → false
        assertFalse("Expected false when dependee name does not match any entry", mic.hasDependers("otherDep"));

        // c) Null argument → false (method does not throw)
        assertFalse("Expected false for null argument (no exception should be thrown)", mic.hasDependers(null));

        // d) Empty/blank argument → false (method does not throw)
        assertFalse("Expected false for empty string argument (no exception should be thrown)", mic.hasDependers(""));
        assertFalse("Expected false for whitespace‑only argument (no exception should be thrown)", mic.hasDependers("   "));
    }
}
