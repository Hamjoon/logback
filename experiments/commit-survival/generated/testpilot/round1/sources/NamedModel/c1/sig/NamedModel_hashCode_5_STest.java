package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Consistency: repeated calls return the same value
        NamedModel modelA = new NamedModel();
        modelA.setName("alpha");
        int firstHash = modelA.hashCode();
        assertEquals("hashCode should be consistent across invocations", firstHash, modelA.hashCode());

        // Equality: two instances with the same name produce the same hash code
        NamedModel modelB = new NamedModel();
        modelB.setName("alpha");
        assertEquals("Objects with identical names must have identical hashCodes",
                modelA.hashCode(), modelB.hashCode());

        // Different names should (normally) yield different hash codes
        NamedModel modelC = new NamedModel();
        modelC.setName("beta");
        assertNotEquals("Objects with different names should have different hashCodes",
                modelA.hashCode(), modelC.hashCode());

        // Null name handling: hashCode should be 0 (as per typical implementation)
        NamedModel modelNull = new NamedModel(); // name defaults to null
        assertEquals("hashCode for a model with null name should be 0", 0, modelNull.hashCode());
    }
}
