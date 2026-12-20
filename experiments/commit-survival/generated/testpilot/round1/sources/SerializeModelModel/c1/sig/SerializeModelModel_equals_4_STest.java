package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class SerializeModelModel_equals_4_STest {

    @Test
    public void testEquals() {
        // Create two fresh instances – they should be equal because they have the same default state.
        SerializeModelModel first = new SerializeModelModel();
        SerializeModelModel second = new SerializeModelModel();

        // Reflexivity
        assertTrue("Object must be equal to itself", first.equals(first));

        // Symmetry & basic equality with another instance having the same state
        assertTrue("Two default‑constructed instances should be equal (symmetry)", first.equals(second));
        assertTrue("Symmetry: second should also consider first equal", second.equals(first));

        // Consistency with null
        assertFalse("Object must not be equal to null", first.equals(null));

        // Consistency with different type
        assertFalse("Object must not be equal to an instance of another class", first.equals("some string"));
    }
}
