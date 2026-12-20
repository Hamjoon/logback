package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Create two ParamModel instances with identical state
        ParamModel p1 = new ParamModel();
        p1.setName("myParam");
        p1.setValue("myValue");

        ParamModel p2 = new ParamModel();
        p2.setName("myParam");
        p2.setValue("myValue");

        // Hash codes must be equal for equal objects
        assertEquals("Hash codes should be equal for objects with same name and value", p1.hashCode(), p2.hashCode());

        // Consistency: repeated calls return the same value
        int firstHash = p1.hashCode();
        assertEquals("Hash code should be consistent across multiple invocations", firstHash, p1.hashCode());

        // Create a different ParamModel (different value) and ensure hash code differs
        ParamModel p3 = new ParamModel();
        p3.setName("myParam");
        p3.setValue("differentValue");

        assertNotEquals("Hash codes should differ when the value differs", p1.hashCode(), p3.hashCode());

        // Create another different ParamModel (different name) and ensure hash code differs
        ParamModel p4 = new ParamModel();
        p4.setName("otherParam");
        p4.setValue("myValue");

        assertNotEquals("Hash codes should differ when the name differs", p1.hashCode(), p4.hashCode());
    }
}
