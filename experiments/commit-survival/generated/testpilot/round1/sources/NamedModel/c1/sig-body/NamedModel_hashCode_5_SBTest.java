package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() {
        // Two instances with the same name should produce identical hash codes
        NamedModel model1 = new NamedModel();
        model1.setName("alpha");
        NamedModel model2 = new NamedModel();
        model2.setName("alpha");

        // An instance with a different name should produce a different hash code
        NamedModel model3 = new NamedModel();
        model3.setName("beta");

        int hash1 = model1.hashCode();
        int hash2 = model2.hashCode();
        int hash3 = model3.hashCode();

        assertEquals("Hash codes must be equal for objects with the same name", hash1, hash2);
        assertNotEquals("Hash codes should differ for objects with different names", hash1, hash3);
    }
}
