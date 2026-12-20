package ch.qos.logback.core.model.processor;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DependencyDefinition_getDependee_1_SBTest {

    @Test
    public void testGetDependee() throws Exception {
        // The production class does not have a no‑arg constructor.
        // Use the available constructor (Model, String). We can safely pass null for the Model
        // because the test only exercises the getDependee() method, which does not depend on it.
        DependencyDefinition dd = new DependencyDefinition(null, "initial");

        // Use reflection to set the private 'dependee' field to a known value
        Field dependeeField = DependencyDefinition.class.getDeclaredField("dependee");
        dependeeField.setAccessible(true);
        dependeeField.set(dd, "myDependee");

        // Verify that getDependee() returns the value we set
        assertEquals("myDependee", dd.getDependee());

        // Also verify the behaviour when the field is null
        dependeeField.set(dd, null);
        assertNull(dd.getDependee());
    }
}
