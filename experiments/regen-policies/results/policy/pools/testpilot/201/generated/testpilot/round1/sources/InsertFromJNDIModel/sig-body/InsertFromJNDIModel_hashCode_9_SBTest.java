package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class InsertFromJNDIModel_hashCode_9_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // create two fresh instances
        InsertFromJNDIModel m1 = new InsertFromJNDIModel();
        InsertFromJNDIModel m2 = new InsertFromJNDIModel();

        // give them identical state
        setField(m1, "as", "someAs");
        setField(m2, "as", "someAs");
        setField(m1, "envEntryName", "myEntry");
        setField(m2, "envEntryName", "myEntry");
        setField(m1, "scopeStr", "global");
        setField(m2, "scopeStr", "global");

        // hashCodes must be equal for equal state
        int hash1 = m1.hashCode();
        int hash2 = m2.hashCode();
        assertEquals("Hash codes should be equal when fields are identical", hash1, hash2);

        // mutate one field in the second instance
        setField(m2, "scopeStr", "local");
        int hash3 = m2.hashCode();

        // hashCodes must now differ
        assertNotEquals("Hash codes should differ after a field change", hash1, hash3);
    }

    /**
     * Utility to set a (possibly private) field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
