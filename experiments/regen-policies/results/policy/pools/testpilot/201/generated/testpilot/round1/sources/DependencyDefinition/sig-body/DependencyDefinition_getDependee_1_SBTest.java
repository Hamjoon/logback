package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.model.processor.DependencyDefinition;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class DependencyDefinition_getDependee_1_SBTest {

    @Test
    public void testGetDependee() throws Exception {
        // Create an instance using the no‑arg constructor (available in the production class)
        DependencyDefinition dd = new DependencyDefinition();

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
