package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Two instances with the same name should have identical hash codes
        NamedModel m1 = new NamedModel();
        m1.setName("alpha");
        NamedModel m2 = new NamedModel();
        m2.setName("alpha");
        assertEquals("Hash codes must be equal for equal names", m1.hashCode(), m2.hashCode());

        // Hash code must be consistent across multiple invocations
        int firstHash = m1.hashCode();
        assertEquals("Hash code must be consistent", firstHash, m1.hashCode());

        // Different names should (in typical implementations) yield different hash codes
        NamedModel m3 = new NamedModel();
        m3.setName("beta");
        assertNotEquals("Hash codes should differ for different names", m1.hashCode(), m3.hashCode());

        // An instance with a null name should not throw and should be consistent
        NamedModel m4 = new NamedModel(); // name remains null
        int nullHash = m4.hashCode();
        assertEquals("Hash code for null name must be consistent", nullHash, m4.hashCode());
    }
}
