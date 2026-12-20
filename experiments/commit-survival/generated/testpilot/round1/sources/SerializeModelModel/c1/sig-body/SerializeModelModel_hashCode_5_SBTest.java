package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SerializeModelModel#hashCode()}.
 *
 * The implementation is:
 * <pre>
 *     return Objects.hash(super.hashCode(), file);
 * </pre>
 * This test verifies that:
 * <ul>
 *   <li>Two freshly created instances (with identical state) have the same hash code.</li>
 *   <li>Changing the {@code file} field changes the hash code.</li>
 *   <li>Instances with the same {@code file} value (and identical super‑state) produce identical hash codes.</li>
 * </ul>
 */
public class SerializeModelModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create two fresh instances
        SerializeModelModel modelA = new SerializeModelModel();
        SerializeModelModel modelB = new SerializeModelModel();

        // Both have the default state (file == null). Their hash codes should be equal.
        assertEquals("Hash codes should match for default instances", modelA.hashCode(), modelB.hashCode());

        // Use reflection to set the private 'file' field on modelA.
        Field fileField = SerializeModelModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(modelA, "testFile.log");

        // modelA now differs from modelB (which still has file == null). Hash codes must differ.
        assertNotEquals("Hash codes must differ when 'file' differs", modelA.hashCode(), modelB.hashCode());

        // Set the same value on modelB.
        fileField.set(modelB, "testFile.log");

        // Now both objects have identical state again; hash codes should be equal.
        assertEquals("Hash codes should match when 'file' is identical", modelA.hashCode(), modelB.hashCode());

        // Change the file on modelB to a different value.
        fileField.set(modelB, "anotherFile.log");

        // Hash codes must diverge again.
        assertNotEquals("Hash codes must differ after changing 'file' to a new value", modelA.hashCode(), modelB.hashCode());
    }
}
