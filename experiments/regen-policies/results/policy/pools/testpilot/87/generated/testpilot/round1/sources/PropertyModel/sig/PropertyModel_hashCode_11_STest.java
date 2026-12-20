package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_hashCode_11_STest {

    @Test
    public void testHashCode() {
        // two objects with identical state must have the same hash code
        PropertyModel p1 = new PropertyModel();
        p1.setName("myProp");
        p1.setValue("myValue");

        PropertyModel p2 = new PropertyModel();
        p2.setName("myProp");
        p2.setValue("myValue");

        assertEquals("Hash codes should be equal for equal objects", p1.hashCode(), p2.hashCode());

        // changing a significant field should (very likely) change the hash code
        PropertyModel p3 = new PropertyModel();
        p3.setName("differentProp");
        p3.setValue("myValue");

        assertNotEquals("Hash codes should differ when state differs", p1.hashCode(), p3.hashCode());
    }
}
