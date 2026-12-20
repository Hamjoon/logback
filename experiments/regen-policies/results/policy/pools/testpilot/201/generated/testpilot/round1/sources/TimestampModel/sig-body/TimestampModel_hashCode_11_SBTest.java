package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TimestampModel_hashCode_11_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create two instances with identical internal state
        TimestampModel tm1 = new TimestampModel();
        TimestampModel tm2 = new TimestampModel();

        // Use reflection to set the private fields that participate in hashCode()
        Field datePatternField = TimestampModel.class.getDeclaredField("datePattern");
        datePatternField.setAccessible(true);
        datePatternField.set(tm1, "yyyy-MM-dd");
        datePatternField.set(tm2, "yyyy-MM-dd");

        Field scopeStrField = TimestampModel.class.getDeclaredField("scopeStr");
        scopeStrField.setAccessible(true);
        scopeStrField.set(tm1, "LOCAL");
        scopeStrField.set(tm2, "LOCAL");

        Field timeReferenceField = TimestampModel.class.getDeclaredField("timeReference");
        timeReferenceField.setAccessible(true);
        // Assuming timeReference is an enum or object; using null for simplicity
        timeReferenceField.set(tm1, null);
        timeReferenceField.set(tm2, null);

        // Verify that hashCode is identical when the state is identical
        assertEquals("Hash codes should be equal for identical state", tm1.hashCode(), tm2.hashCode());

        // Change one field in the second instance
        scopeStrField.set(tm2, "GLOBAL");

        // Verify that hashCode now differs
        assertNotEquals("Hash codes should differ when state differs", tm1.hashCode(), tm2.hashCode());
    }
}
