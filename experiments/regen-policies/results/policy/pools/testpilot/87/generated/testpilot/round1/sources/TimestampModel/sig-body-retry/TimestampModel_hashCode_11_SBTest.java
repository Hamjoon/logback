package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class TimestampModel_hashCode_11_SBTest {

    @Test
    public void testHashCode() throws Exception {
        // Create two instances with identical state
        TimestampModel modelA = new TimestampModel();
        TimestampModel modelB = new TimestampModel();

        // Use reflection to set the private fields (datePattern, scopeStr, timeReference)
        setField(modelA, "datePattern", "yyyy-MM-dd");
        setField(modelA, "scopeStr", "someScope");
        setEnumField(modelA, "timeReference", "ABSOLUTE");

        setField(modelB, "datePattern", "yyyy-MM-dd");
        setField(modelB, "scopeStr", "someScope");
        setEnumField(modelB, "timeReference", "ABSOLUTE");

        // Hash codes must be equal for equal state
        int hashA = modelA.hashCode();
        int hashB = modelB.hashCode();
        assertEquals("Hash codes should be equal for identical models", hashA, hashB);

        // Change one field in modelA and verify hash codes diverge
        setField(modelA, "datePattern", "dd/MM/yyyy");
        int hashAChanged = modelA.hashCode();
        assertNotEquals("Hash codes should differ after state change", hashAChanged, hashB);
    }

    /**
     * Helper that sets a private field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }

    /**
     * Helper that sets a private enum field via reflection, given the enum constant name.
     */
    private static void setEnumField(Object target, String fieldName, String enumConstantName) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        Class<?> enumType = f.getType();
        if (!enumType.isEnum()) {
            throw new IllegalArgumentException("Field " + fieldName + " is not an enum type");
        }
        @SuppressWarnings("unchecked")
        Object enumValue = Enum.valueOf((Class<Enum>) enumType, enumConstantName);
        f.set(target, enumValue);
    }
}
