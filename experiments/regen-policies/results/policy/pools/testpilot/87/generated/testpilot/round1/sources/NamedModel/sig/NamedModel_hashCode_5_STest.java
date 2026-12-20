package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link NamedModel#hashCode()}.
 */
public class NamedModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Objects with the same name should have identical hash codes
        NamedModel modelA = new NamedModel();
        modelA.setName("sameName");
        NamedModel modelB = new NamedModel();
        modelB.setName("sameName");

        assertEquals("Hash codes must be equal for equal names", modelA.hashCode(), modelB.hashCode());

        // Consistency: repeated calls must return the same value
        int firstHash = modelA.hashCode();
        int secondHash = modelA.hashCode();
        assertEquals("Hash code must be consistent across invocations", firstHash, secondHash);

        // Objects with different names should (very likely) have different hash codes
        NamedModel modelC = new NamedModel();
        modelC.setName("differentName");
        // Not a strict requirement, but a useful sanity check
        assertNotEquals("Hash codes should differ for different names", modelA.hashCode(), modelC.hashCode());

        // Objects with null names should also produce a deterministic hash code
        NamedModel modelNull1 = new NamedModel(); // name defaults to null
        NamedModel modelNull2 = new NamedModel(); // name defaults to null
        assertEquals("Hash codes must be equal when both names are null", modelNull1.hashCode(), modelNull2.hashCode());

        // Verify that hashCode does not depend on other mutable state (if any)
        // For this simple model we only have 'name', but we still call hashCode after a no‑op change
        modelA.setName("sameName"); // set to same value again
        assertEquals("Hash code must remain unchanged after setting the same name", firstHash, modelA.hashCode());
    }
}
