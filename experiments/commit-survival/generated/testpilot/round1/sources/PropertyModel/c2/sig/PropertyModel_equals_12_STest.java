package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_equals_12_STest {

    @Test
    public void testEquals() {
        // same instance
        PropertyModel p1 = new PropertyModel();
        p1.setName("myName");
        p1.setValue("myValue");
        assertTrue(p1.equals(p1));

        // equal objects (different instances, same state)
        PropertyModel p2 = new PropertyModel();
        p2.setName("myName");
        p2.setValue("myValue");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // comparison with null
        assertFalse(p1.equals(null));

        // comparison with different type
        assertFalse(p1.equals("someString"));

        // different name
        PropertyModel pDiffName = new PropertyModel();
        pDiffName.setName("otherName");
        pDiffName.setValue("myValue");
        assertFalse(p1.equals(pDiffName));

        // different value
        PropertyModel pDiffValue = new PropertyModel();
        pDiffValue.setName("myName");
        pDiffValue.setValue("otherValue");
        assertFalse(p1.equals(pDiffValue));

        // both name and value differ
        PropertyModel pBothDiff = new PropertyModel();
        pBothDiff.setName("otherName");
        pBothDiff.setValue("otherValue");
        assertFalse(p1.equals(pBothDiff));
    }
}
