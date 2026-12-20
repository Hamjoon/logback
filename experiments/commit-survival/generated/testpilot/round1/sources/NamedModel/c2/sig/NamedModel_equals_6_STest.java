package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_equals_6_STest {

    @Test
    public void testEquals() {
        // reflexivity
        NamedModel modelA = new NamedModel();
        modelA.setName("alpha");
        assertTrue("An object must be equal to itself", modelA.equals(modelA));

        // symmetry & consistency for equal objects
        NamedModel modelB = new NamedModel();
        modelB.setName("alpha");
        assertTrue("Objects with the same name should be equal", modelA.equals(modelB));
        assertTrue("Equality must be symmetric", modelB.equals(modelA));

        // inequality when names differ
        NamedModel modelC = new NamedModel();
        modelC.setName("beta");
        assertFalse("Objects with different names must not be equal", modelA.equals(modelC));
        assertFalse("Equality must be symmetric for non‑equal objects", modelC.equals(modelA));

        // null comparison
        assertFalse("Object must not be equal to null", modelA.equals(null));

        // different class comparison
        assertFalse("Object must not be equal to an instance of another class", modelA.equals("alpha"));
    }
}
