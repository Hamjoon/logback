package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertyModel_hashCode_11_SBTest {

    @Test
    public void testHashCode() {
        // Two objects with identical state must have identical hash codes
        PropertyModel p1 = new PropertyModel();
        p1.setFile("myFile.xml");
        p1.setResource("myResource");
        p1.setScopeStr("context");
        p1.setValue("someValue");

        PropertyModel p2 = new PropertyModel();
        p2.setFile("myFile.xml");
        p2.setResource("myResource");
        p2.setScopeStr("context");
        p2.setValue("someValue");

        assertEquals("Hash codes should be equal for equal objects", p1.hashCode(), p2.hashCode());

        // hashCode must be consistent across multiple invocations
        int first = p1.hashCode();
        int second = p1.hashCode();
        assertEquals("Hash code should be consistent", first, second);

        // Changing any field must affect the hash code
        p2.setValue("differentValue");
        assertNotEquals("Hash codes should differ after state change", p1.hashCode(), p2.hashCode());

        // Objects with all fields null must also produce equal hash codes
        PropertyModel p3 = new PropertyModel();
        p3.setFile(null);
        p3.setResource(null);
        p3.setScopeStr(null);
        p3.setValue(null);

        PropertyModel p4 = new PropertyModel();
        p4.setFile(null);
        p4.setResource(null);
        p4.setScopeStr(null);
        p4.setValue(null);

        assertEquals("Hash codes should be equal when all fields are null", p3.hashCode(), p4.hashCode());
    }
}
