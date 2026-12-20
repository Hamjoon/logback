package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_hashCode_6_SBTest {

    @Test
    public void testHashCode() {
        // Create first instance and set a name
        NamedComponentModel model1 = new NamedComponentModel() {};
        model1.setName("alpha");
        int hash1 = model1.hashCode();

        // The hash code must be stable for the same object with the same state
        assertEquals("Hash code should be consistent on repeated calls", hash1, model1.hashCode());

        // Changing the name must change the hash code (super hash stays the same)
        model1.setName("beta");
        int hash2 = model1.hashCode();
        assertNotEquals("Hash code should change when the name changes", hash1, hash2);

        // Two different instances with the same name must have different hash codes
        // because the implementation incorporates super.hashCode() (object identity)
        NamedComponentModel model2 = new NamedComponentModel() {};
        model2.setName("beta");
        int hash3 = model2.hashCode();
        assertNotEquals("Different instances should have different hash codes even if the name is equal",
                hash2, hash3);
    }
}
