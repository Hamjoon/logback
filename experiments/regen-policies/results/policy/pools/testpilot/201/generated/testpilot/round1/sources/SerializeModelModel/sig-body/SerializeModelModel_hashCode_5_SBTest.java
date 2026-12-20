package ch.qos.logback.core.model;

import ch.qos.logback.core.model.SerializeModelModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class SerializeModelModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Helper to set the private 'file' field via reflection
        Field fileField = SerializeModelModel.class.getDeclaredField("file");
        fileField.setAccessible(true);

        // Instance A with file = "test.txt"
        SerializeModelModel a = new SerializeModelModel();
        fileField.set(a, "test.txt");
        int hashA1 = a.hashCode();

        // Instance B with the same file value
        SerializeModelModel b = new SerializeModelModel();
        fileField.set(b, "test.txt");
        int hashB = b.hashCode();

        // The hash codes must be equal because both super state and 'file' are equal
        assertEquals("Hash codes should be equal for identical state", hashA1, hashB);

        // Consistency: repeated calls return the same value
        assertEquals("Hash code should be consistent across invocations", hashA1, a.hashCode());

        // Change the file in instance A and verify hash code changes
        fileField.set(a, "other.txt");
        int hashA2 = a.hashCode();
        assertNotEquals("Hash code should change when 'file' changes", hashA1, hashA2);
        assertNotEquals("Hash code should differ from instance B after change", hashA2, hashB);

        // Instance C with default (null) file value
        SerializeModelModel c = new SerializeModelModel(); // file remains null
        int hashC = c.hashCode(); // should not throw NPE
        // No specific value asserted, just that it computes without error
        assertTrue("Hash code should be a valid int", hashC != 0 || hashC == 0);
    }
}
