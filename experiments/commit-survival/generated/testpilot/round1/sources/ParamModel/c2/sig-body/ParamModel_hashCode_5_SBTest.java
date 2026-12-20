package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ParamModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() {
        // Two instances with the same non‑null value should have identical hash codes
        ParamModel p1 = new ParamModel();
        p1.setValue("sameValue");
        ParamModel p2 = new ParamModel();
        p2.setValue("sameValue");
        assertEquals("Hash codes must match for equal values", p1.hashCode(), p2.hashCode());

        // Changing the value must affect the hash code
        ParamModel p3 = new ParamModel();
        p3.setValue("differentValue");
        assertNotEquals("Hash codes should differ when values differ", p1.hashCode(), p3.hashCode());

        // Consistency: repeated calls return the same result
        int firstCall = p1.hashCode();
        int secondCall = p1.hashCode();
        assertEquals("hashCode must be consistent across invocations", firstCall, secondCall);

        // Null value handling – two objects with null values should produce the same hash code
        ParamModel pNull1 = new ParamModel(); // value defaults to null
        ParamModel pNull2 = new ParamModel(); // value defaults to null
        assertEquals("Hash codes must match when both values are null", pNull1.hashCode(), pNull2.hashCode());
    }
}
