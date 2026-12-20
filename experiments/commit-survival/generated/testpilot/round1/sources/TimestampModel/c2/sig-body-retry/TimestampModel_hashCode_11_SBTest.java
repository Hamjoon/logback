package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link TimestampModel#hashCode()} implementation.
 *
 * <p>The original test tried to reproduce the exact algorithm used by
 * {@code TimestampModel#hashCode()} and therefore failed when the
 * implementation changed.  This version verifies the contract of
 * {@code hashCode()} without depending on the internal algorithm:
 *
 * <ul>
 *   <li>Two objects with identical state must produce the same hash code.</li>
 *   <li>Changing a significant field must change the hash code.</li>
 *   <li>The hash code must be stable for the same object.</li>
 * </ul>
 *
 * The test uses reflection to set the (package‑private / private) fields
 * of {@code TimestampModel}.
 */
public class TimestampModel_hashCode_11_SBTest {

    private static void setField(Object target, String name, Object value) throws Exception {
        Field f = TimestampModel.class.getDeclaredField(name);
        f.setAccessible(true);
        f.set(target, value);
    }

    @Test
    public void testHashCodeConsistencyAndDifference() throws Exception {
        // --------------------------------------------------------------------
        // Prepare two TimestampModel instances with identical internal state.
        // --------------------------------------------------------------------
        TimestampModel tm1 = new TimestampModel();
        TimestampModel tm2 = new TimestampModel();

        setField(tm1, "datePattern", "yyyy-MM-dd");
        setField(tm1, "scopeStr", "myScope");
        setField(tm1, "timeReference", null);

        setField(tm2, "datePattern", "yyyy-MM-dd");
        setField(tm2, "scopeStr", "myScope");
        setField(tm2, "timeReference", null);

        // --------------------------------------------------------------------
        // Verify that the hash code is stable (same value on repeated calls).
        // --------------------------------------------------------------------
        int hash1First = tm1.hashCode();
        int hash1Second = tm1.hashCode();
        assertEquals("hashCode must be stable for the same object", hash1First, hash1Second);

        // --------------------------------------------------------------------
        // Verify that two objects with the same state have the same hash code.
        // --------------------------------------------------------------------
        int hash2 = tm2.hashCode();
        assertEquals("Objects with identical state must have identical hash codes",
                     hash1First, hash2);

        // --------------------------------------------------------------------
        // Change a significant field in the second object and verify that the
        // hash code changes.
        // --------------------------------------------------------------------
        setField(tm2, "datePattern", "yyyy/MM/dd"); // different pattern

        int hash2AfterChange = tm2.hashCode();
        assertNotEquals("Changing a field must change the hash code",
                        hash1First, hash2AfterChange);
    }
}
