package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedComponentModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class NamedComponentModel_hashCode_6_STest {

    @Test
    public void testHashCode() {
        // Two distinct instances with the same name should produce identical hash codes
        NamedComponentModel model1 = new NamedComponentModel();
        model1.setName("testName");
        NamedComponentModel model2 = new NamedComponentModel();
        model2.setName("testName");
        assertEquals("Hash codes must be equal for equal logical state",
                model1.hashCode(), model2.hashCode());

        // The hash code of an object must be stable across multiple invocations
        int firstHash = model1.hashCode();
        int secondHash = model1.hashCode();
        assertEquals("Hash code must be consistent across calls", firstHash, secondHash);

        // Different names should (in typical implementations) yield different hash codes
        NamedComponentModel model3 = new NamedComponentModel();
        model3.setName("differentName");
        assertNotEquals("Hash codes should differ for different names",
                model1.hashCode(), model3.hashCode());

        // When the name is not set (null), the hash code should be stable for the same instance
        NamedComponentModel modelNull = new NamedComponentModel(); // name remains null
        int nullFirst = modelNull.hashCode();
        int nullSecond = modelNull.hashCode();
        assertEquals("Hash code for a model with null name must be consistent",
                nullFirst, nullSecond);
    }
}
