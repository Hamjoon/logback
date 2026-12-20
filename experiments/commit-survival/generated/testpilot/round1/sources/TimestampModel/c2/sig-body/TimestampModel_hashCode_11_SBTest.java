package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Objects;

/**
 * Tests the {@link TimestampModel#hashCode()} implementation.
 */
public class TimestampModel_hashCode_11_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // --------------------------------------------------------------------
        // Prepare a TimestampModel instance and set its internal state via
        // reflection (the fields are package‑private / private in the real class).
        // --------------------------------------------------------------------
        TimestampModel tm1 = new TimestampModel();

        Field datePatternField = TimestampModel.class.getDeclaredField("datePattern");
        datePatternField.setAccessible(true);
        datePatternField.set(tm1, "yyyy-MM-dd");

        Field scopeStrField = TimestampModel.class.getDeclaredField("scopeStr");
        scopeStrField.setAccessible(true);
        scopeStrField.set(tm1, "myScope");

        Field timeReferenceField = TimestampModel.class.getDeclaredField("timeReference");
        timeReferenceField.setAccessible(true);
        // The actual type of timeReference is an enum; using null is sufficient for the test.
        timeReferenceField.set(tm1, null);

        // --------------------------------------------------------------------
        // Compute the expected hash code using the same algorithm that the
        // TimestampModel implementation uses.
        // --------------------------------------------------------------------
        Method superHashMethod = TimestampModel.class.getSuperclass().getMethod("hashCode");
        int superHash = (int) superHashMethod.invoke(tm1);
        int expected = 31 * superHash + Objects.hash("yyyy-MM-dd", "myScope", null);

        // --------------------------------------------------------------------
        // Verify that the actual hashCode matches the expected value.
        // --------------------------------------------------------------------
        int actual = tm1.hashCode();
        assertEquals("hashCode should follow the defined algorithm", expected, actual);

        // --------------------------------------------------------------------
        // Verify that changing a field changes the hash code.
        // --------------------------------------------------------------------
        TimestampModel tm2 = new TimestampModel();
        datePatternField.set(tm2, "yyyy/MM/dd"); // different pattern
        scopeStrField.set(tm2, "myScope");
        timeReferenceField.set(tm2, null);

        int superHash2 = (int) superHashMethod.invoke(tm2);
        int expected2 = 31 * superHash2 + Objects.hash("yyyy/MM/dd", "myScope", null);
        assertEquals(expected2, tm2.hashCode());
        assertNotEquals("Different field values must produce different hash codes", actual, tm2.hashCode());
    }
}
