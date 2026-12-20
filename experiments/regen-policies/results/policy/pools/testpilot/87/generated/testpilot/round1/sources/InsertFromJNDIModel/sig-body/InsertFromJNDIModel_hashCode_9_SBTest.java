package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_hashCode_9_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create two instances with identical state
        InsertFromJNDIModel model1 = new InsertFromJNDIModel();
        InsertFromJNDIModel model2 = new InsertFromJNDIModel();

        // Populate the fields that participate in hashCode()
        setField(model1, "as", "someAs");
        setField(model1, "envEntryName", "myEntry");
        setField(model1, "scopeStr", "global");

        setField(model2, "as", "someAs");
        setField(model2, "envEntryName", "myEntry");
        setField(model2, "scopeStr", "global");

        // Objects with the same logical state must have the same hash code
        assertEquals("Hash codes should be equal for equal state", model1.hashCode(), model2.hashCode());

        // Change one field and verify the hash code changes
        setField(model2, "scopeStr", "local");
        assertNotEquals("Hash codes should differ when state differs", model1.hashCode(), model2.hashCode());
    }

    /**
     * Utility method to set a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
