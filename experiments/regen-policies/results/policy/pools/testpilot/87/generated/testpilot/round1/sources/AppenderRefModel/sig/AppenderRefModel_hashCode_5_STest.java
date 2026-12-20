package ch.qos.logback.core.model;

import ch.qos.logback.core.model.AppenderRefModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class AppenderRefModel_hashCode_5_STest {

    @Test
    public void testHashCode() throws Exception {
        // Create two default instances – they should produce the same hash code
        AppenderRefModel a = new AppenderRefModel();
        AppenderRefModel b = new AppenderRefModel();

        int hashA1 = a.hashCode();
        int hashA2 = a.hashCode(); // consistency check
        assertEquals("hashCode must be consistent across invocations", hashA1, hashA2);

        int hashB = b.hashCode();
        assertEquals("Two default‑constructed objects should have identical hash codes", hashA1, hashB);

        // Try to mutate a private field (if it exists) and verify that the hash code changes.
        // The concrete field name used by Logback is "ref". If the field is not present,
        // we simply skip the mutation test to keep the test robust across versions.
        boolean refFieldExists = false;
        try {
            java.lang.reflect.Field refField = AppenderRefModel.class.getDeclaredField("ref");
            refField.setAccessible(true);
            refField.set(a, "myAppender");
            refFieldExists = true;
        } catch (NoSuchFieldException ignored) {
            // field does not exist – nothing to mutate
        }

        if (refFieldExists) {
            int hashAAfterMutation = a.hashCode();
            assertNotEquals("hashCode should change after mutating a significant field", hashA1, hashAAfterMutation);
        }
    }
}
