package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_equals_12_STest {

    @Test
    public void testEquals() {
        // Instance with name="foo", value="bar"
        PropertyModel p1 = new PropertyModel();
        p1.setName("foo");
        p1.setValue("bar");

        // Another instance with same state
        PropertyModel p2 = new PropertyModel();
        p2.setName("foo");
        p2.setValue("bar");

        // Different name
        PropertyModel pDiffName = new PropertyModel();
        pDiffName.setName("baz");
        pDiffName.setValue("bar");

        // Different value
        PropertyModel pDiffValue = new PropertyModel();
        pDiffValue.setName("foo");
        pDiffValue.setValue("baz");

        // Reflexive
        assertTrue(p1.equals(p1));

        // Symmetric & consistent for equal objects
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // Null comparison
        assertFalse(p1.equals(null));

        // Different class comparison
        assertFalse(p1.equals("some string"));

        // Different name
        assertFalse(p1.equals(pDiffName));

        // Different value
        assertFalse(p1.equals(pDiffValue));
    }
}
