package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class Model_equals_21_STest {

    @Test
    public void testEquals() {
        // Create two distinct Model instances
        Model modelA = new Model();
        Model modelB = new Model();

        // Reflexivity: an object must be equal to itself
        assertTrue("Model should be equal to itself (reflexive)", modelA.equals(modelA));

        // Symmetry & consistency with a different instance (we expect inequality because we have no state set)
        assertFalse("Two different Model instances should not be equal by default", modelA.equals(modelB));
        assertFalse("Symmetric check: the second instance should also not be equal to the first", modelB.equals(modelA));

        // Null comparison: any non‑null object must not be equal to null
        assertFalse("Model should not be equal to null", modelA.equals(null));

        // Different class comparison: should return false
        Object otherObject = new Object();
        assertFalse("Model should not be equal to an instance of a different class", modelA.equals(otherObject));
    }
}
