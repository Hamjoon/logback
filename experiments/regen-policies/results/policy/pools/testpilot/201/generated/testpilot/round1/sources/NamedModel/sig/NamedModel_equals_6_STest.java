package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_equals_6_STest {

    @Test
    public void testEquals() {
        // Create three NamedModel instances
        NamedModel modelA = new NamedModel();
        modelA.setName("alpha");

        NamedModel modelB = new NamedModel();
        modelB.setName("alpha"); // same name as modelA

        NamedModel modelC = new NamedModel();
        modelC.setName("beta"); // different name

        // Reflexivity
        assertTrue("An object must be equal to itself", modelA.equals(modelA));

        // Symmetry & consistency for equal objects (same name)
        assertTrue("Objects with the same name should be equal", modelA.equals(modelB));
        assertTrue("Symmetric check: modelB should equal modelA", modelB.equals(modelA));

        // Inequality for different names
        assertFalse("Objects with different names must not be equal", modelA.equals(modelC));
        assertFalse("Symmetric check: modelC must not equal modelA", modelC.equals(modelA));

        // Comparison with null
        assertFalse("Any object must not be equal to null", modelA.equals(null));

        // Comparison with an object of a different class
        assertFalse("Objects of different classes must not be equal", modelA.equals(new Object()));
    }
}
