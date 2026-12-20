package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_hashCode_6_SBTest {

    @Test
    public void testHashCode() {
        // Create two instances with the same name
        NamedComponentModel modelA = new NamedComponentModel();
        NamedComponentModel modelB = new NamedComponentModel();

        // Assuming a standard bean setter for the name property
        modelA.setName("sameName");
        modelB.setName("sameName");

        // The hash codes should be equal because the relevant state (name) is equal
        assertEquals("Hash codes should match for equal names", modelA.hashCode(), modelB.hashCode());

        // Consistency: repeated calls must return the same value
        int firstHash = modelA.hashCode();
        int secondHash = modelA.hashCode();
        assertEquals("Hash code must be consistent across invocations", firstHash, secondHash);

        // Change the name of one instance
        modelB.setName("differentName");

        // Now the hash codes should differ (high probability, given the implementation)
        assertNotEquals("Hash codes should differ after name change", modelA.hashCode(), modelB.hashCode());

        // Verify that a null name is handled without throwing and still produces a hash code
        NamedComponentModel modelC = new NamedComponentModel();
        modelC.setName(null);
        // No exception should be thrown; just ensure a hash code is produced
        int hashWithNull = modelC.hashCode();
        // The hash code should be deterministic
        assertEquals("Hash code with null name should be deterministic", hashWithNull, modelC.hashCode());
    }
}
