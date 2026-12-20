package ch.qos.logback.core.model;

import ch.qos.logback.core.model.NamedModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link NamedModel#hashCode()}.
 */
public class NamedModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create two distinct instances
        NamedModel modelA = new NamedModel();
        NamedModel modelB = new NamedModel();

        // Access the private 'name' field via reflection
        Field nameField = NamedModel.class.getDeclaredField("name");
        nameField.setAccessible(true);

        // Give both instances the same name
        nameField.set(modelA, "commonName");
        nameField.set(modelB, "commonName");

        // Hash codes must be equal when the logical state is equal
        int hashA1 = modelA.hashCode();
        int hashB1 = modelB.hashCode();
        assertEquals("Hash codes should match for equal names", hashA1, hashB1);

        // Hash code must be stable for the same object
        assertEquals("Hash code should be consistent across invocations", hashA1, modelA.hashCode());

        // Change the name of one instance
        nameField.set(modelB, "differentName");

        // The hash code should now differ
        int hashB2 = modelB.hashCode();
        assertNotEquals("Hash codes should differ after name change", hashA1, hashB2);
    }
}
