package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // When name is null, hashCode should be 0 (as per typical implementation)
        NamedModel model1 = new NamedModel();
        NamedModel model2 = new NamedModel();
        assertEquals(0, model1.hashCode());
        assertEquals(0, model2.hashCode());

        // Two models with the same name must have identical hash codes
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
