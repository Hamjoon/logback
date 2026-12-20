package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class NamedComponentModel_hashCode_6_STest {

    @Test
    public void testHashCode() {
        // Create two instances with the same logical state
        NamedComponentModel modelA = new NamedComponentModel();
        modelA.setName("sameName");
        NamedComponentModel modelB = new NamedComponentModel();
        modelB.setName("sameName");

        // Hash code must be consistent across multiple invocations
        int firstHash = modelA.hashCode();
        assertEquals("hashCode should be consistent", firstHash, modelA.hashCode());
        assertEquals("hashCode should be consistent", firstHash, modelA.hashCode());

        // Equal objects must have the same hash code
        assertEquals("Objects with identical state must have identical hash codes",
                modelA.hashCode(), modelB.hashCode());

        // Objects with different state should (very likely) have different hash codes
        NamedComponentModel modelC = new NamedComponentModel();
        modelC.setName("differentName");
        assertThat("Objects with different state should have different hash codes",
                modelA.hashCode(), not(equalTo(modelC.hashCode())));
    }
}
