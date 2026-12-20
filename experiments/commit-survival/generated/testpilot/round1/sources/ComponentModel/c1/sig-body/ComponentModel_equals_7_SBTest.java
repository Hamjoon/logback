package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ComponentModel_equals_7_SBTest {

    @Test
    public void testEquals() {
        // Create two distinct instances
        ComponentModel first = new ComponentModel();
        ComponentModel second = new ComponentModel();

        // Reflexivity
        assertTrue("Object should be equal to itself", first.equals(first));

        // Null comparison
        assertFalse("Object should not be equal to null", first.equals(null));

        // Different type comparison
        assertFalse("Object should not be equal to an instance of another class", first.equals(new Object()));

        // Both className fields are null – super.equals should allow the comparison to continue
        // (assuming the superclass does not reject null fields). They should be considered equal.
        assertTrue("Objects with both className null should be equal", first.equals(second));

        // Set identical className values – should be equal
        first.setClassName("com.example.Foo");
        second.setClassName("com.example.Foo");
        assertTrue("Objects with the same className should be equal", first.equals(second));

        // Change className on one instance – should not be equal
        second.setClassName("com.example.Bar");
        assertFalse("Objects with different className values should not be equal", first.equals(second));
    }
}
