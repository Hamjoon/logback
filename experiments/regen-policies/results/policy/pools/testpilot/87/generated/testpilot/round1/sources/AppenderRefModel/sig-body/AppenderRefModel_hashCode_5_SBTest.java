package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AppenderRefModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create first instance and set its "ref" field to "appenderA"
        AppenderRefModel modelA1 = new AppenderRefModel();
        setRefField(modelA1, "appenderA");

        // Create second instance with the same "ref" value
        AppenderRefModel modelA2 = new AppenderRefModel();
        setRefField(modelA2, "appenderA");

        // Instances with identical "ref" should have identical hash codes
        assertEquals("Hash codes should be equal for identical ref values",
                modelA1.hashCode(), modelA2.hashCode());

        // Create a third instance with a different "ref" value
        AppenderRefModel modelB = new AppenderRefModel();
        setRefField(modelB, "appenderB");

        // Instances with different "ref" values should (very likely) have different hash codes
        assertNotEquals("Hash codes should differ for different ref values",
                modelA1.hashCode(), modelB.hashCode());
    }

    /**
     * Utility method to set the private {@code ref} field of {@link AppenderRefModel}
     * via reflection. This avoids a dependency on a public setter that may not exist.
     */
    private static void setRefField(AppenderRefModel model, String refValue) throws Exception {
        Field refField = AppenderRefModel.class.getDeclaredField("ref");
        refField.setAccessible(true);
        refField.set(model, refValue);
    }
}
