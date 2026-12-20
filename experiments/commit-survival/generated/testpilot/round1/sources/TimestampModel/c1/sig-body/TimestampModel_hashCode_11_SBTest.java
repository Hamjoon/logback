package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#hashCode()}.
 */
public class TimestampModel_hashCode_11_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create two independent instances
        TimestampModel tm1 = new TimestampModel();
        TimestampModel tm2 = new TimestampModel();

        // Initialise both with identical field values via reflection
        setField(tm1, "datePattern", "yyyy-MM-dd");
        setField(tm1, "scopeStr", "myScope");
        setField(tm1, "timeReference", "myRef");

        setField(tm2, "datePattern", "yyyy-MM-dd");
        setField(tm2, "scopeStr", "myScope");
        setField(tm2, "timeReference", "myRef");

        // Hash codes must be equal for objects with the same state
        assertEquals("Hash codes should match for equal state", tm1.hashCode(), tm2.hashCode());

        // Hash code must be stable across multiple invocations on the same instance
        int firstCall = tm1.hashCode();
        int secondCall = tm1.hashCode();
        assertEquals("Hash code should be stable across calls", firstCall, secondCall);

        // Change a single field in the second instance
        setField(tm2, "datePattern", "dd/MM/yyyy");

        // The hash codes should now differ (highly likely given the implementation)
        assertNotEquals("Hash codes should differ after state change", tm1.hashCode(), tm2.hashCode());
    }

    /**
     * Utility method to set a private field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
