package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_equals_12_SBTest {

    @Test
    public void testEquals() {
        // create two identical PropertyModel instances
        PropertyModel p1 = new PropertyModel();
        p1.setName("myProp");
        p1.setValue("val");
        p1.setScopeStr("context");
        p1.setFile("path/file");
        p1.setResource("res");

        PropertyModel p2 = new PropertyModel();
        p2.setName("myProp");
        p2.setValue("val");
        p2.setScopeStr("context");
        p2.setFile("path/file");
        p2.setResource("res");

        // reflexive
        assertTrue(p1.equals(p1));

        // symmetric and transitive for equal objects
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));
        assertEquals(p1.hashCode(), p2.hashCode());

        // not equal to null
        assertFalse(p1.equals(null));

        // not equal to an object of a different class
        assertFalse(p1.equals("some string"));

        // change each field one by one and verify inequality

        // different name
        PropertyModel diff = new PropertyModel();
        diff.setName("otherProp");
        diff.setValue("val");
        diff.setScopeStr("context");
        diff.setFile("path/file");
        diff.setResource("res");
        assertFalse(p1.equals(diff));

        // different value
        diff = new PropertyModel();
        diff.setName("myProp");
        diff.setValue("otherVal");
        diff.setScopeStr("context");
        diff.setFile("path/file");
        diff.setResource("res");
        assertFalse(p1.equals(diff));

        // different scopeStr
        diff = new PropertyModel();
        diff.setName("myProp");
        diff.setValue("val");
        diff.setScopeStr("otherScope");
        diff.setFile("path/file");
        diff.setResource("res");
        assertFalse(p1.equals(diff));

        // different file
        diff = new PropertyModel();
        diff.setName("myProp");
        diff.setValue("val");
        diff.setScopeStr("context");
        diff.setFile("other/path");
        diff.setResource("res");
        assertFalse(p1.equals(diff));

        // different resource
        diff = new PropertyModel();
        diff.setName("myProp");
        diff.setValue("val");
        diff.setScopeStr("context");
        diff.setFile("path/file");
        diff.setResource("otherRes");
        assertFalse(p1.equals(diff));
    }
}
