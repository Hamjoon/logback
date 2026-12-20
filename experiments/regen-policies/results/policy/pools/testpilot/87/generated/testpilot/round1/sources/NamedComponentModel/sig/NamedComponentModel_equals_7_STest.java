package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_equals_7_STest {

    @Test
    public void testEquals() {
        // Create two fresh instances
        NamedComponentModel modelA = new NamedComponentModel();
        NamedComponentModel modelB = new NamedComponentModel();

        // Reflexivity: an object must be equal to itself
        assertTrue("Object should be equal to itself", modelA.equals(modelA));

        // Null comparison: must return false
        assertFalse("Object should not be equal to null", modelA.equals(null));

        // Different type comparison: must return false
        assertFalse("Object should not be equal to an instance of another class",
                modelA.equals("some string"));

        // Both have default (null) names – they should be considered equal
        assertTrue("Two default‑constructed models should be equal", modelA.equals(modelB));

        // Set name only on the first model – now they differ
        modelA.setName("first");
        assertFalse("Models with different names should not be equal", modelA.equals(modelB));

        // Set the same name on the second model – they become equal again
        modelB.setName("first");
        assertTrue("Models with the same name should be equal", modelA.equals(modelB));

        // Change the name on the second model – inequality restored
        modelB.setName("second");
        assertFalse("Models with different names after change should not be equal", modelA.equals(modelB));
    }
}
