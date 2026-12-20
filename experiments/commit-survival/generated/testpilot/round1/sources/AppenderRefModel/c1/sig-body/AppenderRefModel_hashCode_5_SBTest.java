package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() {
        // Create two instances with the same ref value
        AppenderRefModel model1 = new AppenderRefModel();
        model1.setRef("myAppender");

        AppenderRefModel model2 = new AppenderRefModel();
        model2.setRef("myAppender");

        // Identical ref values must yield identical hash codes
        assertEquals("Hash codes should be equal for identical ref values",
                model1.hashCode(), model2.hashCode());

        // Changing the ref on one instance must change its hash code
        int originalHash = model1.hashCode();
        model2.setRef("otherAppender");
        int alteredHash = model2.hashCode();

        assertNotEquals("Hash code should change when ref changes",
                originalHash, alteredHash);
    }
}
