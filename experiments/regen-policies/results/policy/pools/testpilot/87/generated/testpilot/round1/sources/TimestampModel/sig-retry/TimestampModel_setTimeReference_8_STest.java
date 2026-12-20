package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#setTimeReference(String)}.
 * The test verifies that a valid time reference string is stored correctly,
 * that an arbitrary (but non‑null) string is also stored (the implementation
 * does not validate the value), and that passing {@code null} results in an
 * exception (the exact type is not part of the public contract).
 */
public class TimestampModel_setTimeReference_8_STest {

    @Test
    public void testSetTimeReference() throws Exception {
        TimestampModel model = new TimestampModel();

        // ---- valid value ----------------------------------------------------
        String validRef = "relative";               // a typical allowed value
        model.setTimeReference(validRef);
        assertFieldEquals(model, validRef);

        // ---- arbitrary (invalid) value ---------------------------------------
        String invalidRef = "not-a-valid-reference";
        model.setTimeReference(invalidRef);
        // The implementation does not reject the value, it simply stores it.
        assertFieldEquals(model, invalidRef);

        // ---- null value ------------------------------------------------------
        try {
            model.setTimeReference(null);
            fail("Expected an exception when passing null to setTimeReference");
        } catch (Exception e) {
            // The contract does not specify the exact exception type.
            // Accept either IllegalArgumentException or NullPointerException.
            assertTrue(e instanceof IllegalArgumentException || e instanceof NullPointerException);
        }
    }

    /**
     * Helper that uses reflection to read the private {@code timeReference}
     * field from {@link TimestampModel} and asserts that it equals the expected value.
     */
    private static void assertFieldEquals(TimestampModel model, String expected) throws Exception {
        Field timeRefField = TimestampModel.class.getDeclaredField("timeReference");
        timeRefField.setAccessible(true);
        Object storedValue = timeRefField.get(model);
        assertEquals("The timeReference field should contain the value set via setTimeReference",
                     expected, storedValue);
    }
}
