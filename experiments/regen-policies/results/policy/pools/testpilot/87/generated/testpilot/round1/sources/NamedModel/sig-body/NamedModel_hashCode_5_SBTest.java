package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class NamedModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() {
        // Two instances with default (null) name – hashCodes should be equal
        NamedModel modelA = new NamedModel();
        NamedModel modelB = new NamedModel();
        assertEquals("HashCodes should match when both names are null", modelA.hashCode(), modelB.hashCode());

        // Set the same non‑null name on both – hashCodes should still match
        modelA.setName("sameName");
        modelB.setName("sameName");
        assertEquals("HashCodes should match when names are equal", modelA.hashCode(), modelB.hashCode());

        // Different name – hashCodes should differ (high probability)
        NamedModel modelC = new NamedModel();
        modelC.setName("differentName");
        assertNotEquals("HashCodes should differ when names differ", modelA.hashCode(), modelC.hashCode());

        // Change name of one instance – hashCode must change accordingly
        modelB.setName("anotherName");
        assertNotEquals("HashCodes should differ after name change", modelA.hashCode(), modelB.hashCode());
    }
}
