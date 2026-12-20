package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // When name is null, hashCode should fall back to the object's identity hash code
        NamedModel model1 = new NamedModel();
        NamedModel model2 = new NamedModel();

        assertEquals(System.identityHashCode(model1), model1.hashCode());
        assertEquals(System.identityHashCode(model2), model2.hashCode());

        // Two models with the same non‑null name must have identical hash codes
        String commonName = "commonName";
        model1.setName(commonName);
        model2.setName(new String(commonName)); // distinct String instance but same content

        assertEquals(commonName.hashCode(), model1.hashCode());
        assertEquals(model1.hashCode(), model2.hashCode());

        // Changing the name should affect the hash code
        model2.setName("differentName");
        assertNotEquals(model1.hashCode(), model2.hashCode());
    }
}
