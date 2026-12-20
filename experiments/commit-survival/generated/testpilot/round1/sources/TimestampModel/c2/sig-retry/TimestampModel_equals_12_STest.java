package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Fixed test for {@link TimestampModel#equals(Object)}.
 *
 * The original test tried to call {@code setPattern(String)} which does not exist
 * in the current {@code TimestampModel} API.  To keep the intent of the test
 * (checking that a change in the {@code pattern} property affects equality) we
 * set the private {@code pattern} field via reflection.
 */
public class TimestampModel_equals_12_STest {

    /**
     * Helper that sets the {@code pattern} field of a {@link TimestampModel}
     * instance using reflection.
     *
     * @param model   the instance to modify
     * @param pattern the pattern value to set
     */
    private static void setPatternReflectively(TimestampModel model, String pattern) {
        try {
            Field f = TimestampModel.class.getDeclaredField("pattern");
            f.setAccessible(true);
            f.set(model, pattern);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If the field does not exist or cannot be accessed, fail the test.
            fail("Unable to set 'pattern' field reflectively: " + e.getMessage());
        }
    }

    @Test
    public void testEquals() {
        // Create two fresh instances – they should be equal because all fields have default values.
        TimestampModel tm1 = new TimestampModel();
        TimestampModel tm2 = new TimestampModel();

        // Reflexivity
        assertTrue("Object must be equal to itself", tm1.equals(tm1));

        // Symmetry and basic equality with another default‑initialized instance
        assertTrue("Two default instances should be equal", tm1.equals(tm2));
        assertTrue("Equality must be symmetric", tm2.equals(tm1));

        // Comparison with null must return false
        assertFalse("Object must not be equal to null", tm1.equals(null));

        // Comparison with an object of a different type must return false
        assertFalse("Object must not be equal to an instance of another class", tm1.equals("some string"));

        // Change a property on the first instance and verify inequality.
        // The 'pattern' property is the one that influences equality.
        setPatternReflectively(tm1, "yyyy-MM-dd");
        assertFalse("Instances with different pattern values must not be equal", tm1.equals(tm2));

        // Make the second instance match the first and verify equality again
        setPatternReflectively(tm2, "yyyy-MM-dd");
        assertTrue("Instances with identical pattern values must be equal", tm1.equals(tm2));
        assertTrue("Equality must remain symmetric after mutation", tm2.equals(tm1));
    }
}
