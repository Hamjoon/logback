package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;

import static org.junit.Assert.*;

public class ModelInterpretationContext_getDependencyDefinitions_23_SBTest {

    @Test
    public void testGetDependencyDefinitions() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a ModelInterpretationContext with the constructor
        // that is actually available in this version of Logback.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        Object mockModel = Mockito.mock(Object.class); // the second argument is just an Object

        ModelInterpretationContext mic = new ModelInterpretationContext(mockContext, mockModel);

        // -----------------------------------------------------------------
        // Build a DependencyDefinition instance via reflection (the class is
        // package‑private, therefore we cannot refer to it directly).
        // -----------------------------------------------------------------
        String depName = "myAppender";
        String depClass = "ch.qos.logback.core.Appender";

        Class<?> depDefClass = Class.forName(
                "ch.qos.logback.core.model.processor.ModelInterpretationContext$DependencyDefinition");

        Constructor<?> depDefCtor = depDefClass.getDeclaredConstructor(String.class, String.class);
        depDefCtor.setAccessible(true);
        Object depDef = depDefCtor.newInstance(depName, depClass);

        // -----------------------------------------------------------------
        // Add the dependency definition using the reflective add method.
        // -----------------------------------------------------------------
        Method addMethod = ModelInterpretationContext.class.getMethod("addDependencyDefinition", depDefClass);
        addMethod.invoke(mic, depDef);

        // -----------------------------------------------------------------
        // Retrieve the (unmodifiable) list of definitions.
        // -----------------------------------------------------------------
        Method getMethod = ModelInterpretationContext.class.getMethod("getDependencyDefinitions");
        @SuppressWarnings("unchecked")
        List<Object> deps = (List<Object>) getMethod.invoke(mic);

        // -----------------------------------------------------------------
        // Verify the list contains exactly one element with the expected values.
        // -----------------------------------------------------------------
        assertEquals("There should be exactly one dependency definition", 1, deps.size());

        Object retrievedDef = deps.get(0);
        Method getName = depDefClass.getMethod("getName");
        Method getClassName = depDefClass.getMethod("getClassName");

        assertEquals("Dependency name should match", depName, getName.invoke(retrievedDef));
        assertEquals("Dependency class name should match", depClass, getClassName.invoke(retrievedDef));

        // -----------------------------------------------------------------
        // Verify that the returned list is unmodifiable.
        // -----------------------------------------------------------------
        try {
            deps.add(retrievedDef);
            fail("Expected UnsupportedOperationException when modifying the returned list");
        } catch (UnsupportedOperationException expected) {
            // success – list is unmodifiable
        }
    }
}
