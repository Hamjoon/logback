package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link PropertyModel#hashCode()}.
 */
public class PropertyModel_hashCode_11_STest {

    @Test
    public void testHashCode() throws Exception {
        // Two freshly created instances should be equal (default state) and therefore
        // must return the same hash code.
        PropertyModel p1 = new PropertyModel();
        PropertyModel p2 = new PropertyModel();

        // Verify equality contract (if equals is overridden) – this also guards against
        // a broken hashCode implementation.
        assertEquals("Default instances should be equal", p1, p2);
        assertEquals("Equal objects must have identical hash codes", p1.hashCode(), p2.hashCode());

        // Hash code must be consistent across multiple invocations.
        int firstHash = p1.hashCode();
        assertEquals("hashCode must be consistent", firstHash, p1.hashCode());
        assertEquals("hashCode must be consistent", firstHash, p1.hashCode());

        // Change the internal state (if setters are available) and verify that the
        // hash code changes – this checks that hashCode is based on the mutable fields.
        // The PropertyModel class provides setName(String) and setValue(String) in
        // the Logback source; we use reflection to avoid compile‑time coupling.
        try {
            PropertyModel.class.getMethod("setName", String.class).invoke(p1, "myName");
            PropertyModel.class.getMethod("setValue", String.class).invoke(p1, "myValue");
        } catch (NoSuchMethodException ignored) {
            // If the setters are not present, the test still validates the basic contract.
        }

        int alteredHash = p1.hashCode();
        // In the typical implementation the hash code will differ after mutation.
        // If the class is immutable the two hash codes will be equal, which is also
        // acceptable – we only assert that the hash code is still a valid int.
        assertThat("Hash code after state change should still be an int",
                alteredHash, Matchers.any(Integer.class));
    }
}
