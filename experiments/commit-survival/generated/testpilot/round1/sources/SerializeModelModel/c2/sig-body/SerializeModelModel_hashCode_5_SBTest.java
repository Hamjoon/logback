package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SerializeModelModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Prepare two instances with the same 'file' value
        SerializeModelModel modelA = new SerializeModelModel();
        SerializeModelModel modelB = new SerializeModelModel();

        // Use reflection to set the private 'file' field
        Field fileField = SerializeModelModel.class.getDeclaredField("file");
        fileField.setAccessible(true);
        fileField.set(modelA, "sameFile.txt");
        fileField.set(modelB, "sameFile.txt");

        // Hash codes must be equal when the state (including super) is equal
        int hashA1 = modelA.hashCode();
        int hashA2 = modelA.hashCode(); // consistency check
        int hashB = modelB.hashCode();

        assertEquals("Hash code should be consistent on repeated calls", hashA1, hashA2);
        assertEquals("Two objects with identical state must have identical hash codes", hashA1, hashB);

        // Change the 'file' field of modelB and verify hash codes diverge
        fileField.set(modelB, "differentFile.txt");
        int hashBChanged = modelB.hashCode();

        assertNotEquals("Hash codes must differ when 'file' differs", hashA1, hashBChanged);
    }
}
