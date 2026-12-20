package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test class for {@link NamedComponentModel#hashCode()}.
 * <p>
 * The test verifies that:
 * <ul>
 *   <li>Two instances with the same {@code name} (and identical super‑class state) produce the same hash code.</li>
 *   <li>Changing the {@code name} changes the hash code.</li>
 *   <li>The hash code is consistent across multiple invocations.</li>
 * </ul>
 */
public class NamedComponentModel_hashCode_6_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create two fresh instances
        NamedComponentModel modelA = new NamedComponentModel();
        NamedComponentModel modelB = new NamedComponentModel();

        // Use reflection to set the private 'name' field (the class does not expose a public setter in the source snippet)
        Field nameField = NamedComponentModel.class.getDeclaredField("name");
        nameField.setAccessible(true);
        nameField.set(modelA, "sameName");
        nameField.set(modelB, "sameName");

        // Same name → same hash code (assuming identical super‑class state)
        assertEquals("Hash codes should be equal when names are equal", modelA.hashCode(), modelB.hashCode());

        // Consistency: repeated calls return the same value
        int firstHash = modelA.hashCode();
        assertEquals("Hash code should be consistent across invocations", firstHash, modelA.hashCode());

        // Change the name of one instance
        nameField.set(modelB, "differentName");

        // Different name → hash codes should differ (very likely, though not guaranteed by contract)
        assertNotEquals("Hash codes should differ when names differ", modelA.hashCode(), modelB.hashCode());
    }
}
