package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link TimestampModel#hashCode()}.
 */
public class TimestampModel_hashCode_11_STest {

    @Test
    public void testHashCode() {
        // Create two instances with identical state
        TimestampModel tm1 = new TimestampModel();
        tm1.setPattern("yyyy-MM-dd HH:mm:ss");
        tm1.setTimeZone("UTC");
        tm1.setLocale("en");

        TimestampModel tm2 = new TimestampModel();
        tm2.setPattern("yyyy-MM-dd HH:mm:ss");
        tm2.setTimeZone("UTC");
        tm2.setLocale("en");

        // hashCode must be deterministic
        int hash1First = tm1.hashCode();
        int hash1Second = tm1.hashCode();
        assertEquals("hashCode should be deterministic for the same instance", hash1First, hash1Second);

        // Equal objects (as defined by the model's equals implementation) must have the same hashCode
        assertEquals("Objects with identical state must have identical hashCodes", tm1.hashCode(), tm2.hashCode());

        // Change a field in the second instance – the hashCode should now differ (high probability)
        tm2.setPattern("dd/MM/yyyy");
        int hashAfterChange = tm2.hashCode();
        assertThat("Changing a significant field should affect hashCode", hashAfterChange, Matchers.not(hash1First));
    }
}
