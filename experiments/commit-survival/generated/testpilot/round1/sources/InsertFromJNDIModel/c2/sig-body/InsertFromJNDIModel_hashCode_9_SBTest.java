package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link InsertFromJNDIModel#hashCode()}.
 */
public class InsertFromJNDIModel_hashCode_9_SBTest {

    /**
     * Verifies that two instances with identical {@code as}, {@code envEntryName}
     * and {@code scopeStr} values produce the same hash code, and that a change
     * to any of those fields results in a different hash code.
     */
    @Test
    public void testHashCode() throws Exception {
        // first instance
        InsertFromJNDIModel modelA = new InsertFromJNDIModel();
        setField(modelA, "as", "valueA");
        setField(modelA, "envEntryName", "entryA");
        setField(modelA, "scopeStr", "scopeA");

        // second instance – same field values as modelA
        InsertFromJNDIModel modelB = new InsertFromJNDIModel();
        setField(modelB, "as", "valueA");
        setField(modelB, "envEntryName", "entryA");
        setField(modelB, "scopeStr", "scopeA");

        // third instance – differs in one field
        InsertFromJNDIModel modelC = new InsertFromJNDIModel();
        setField(modelC, "as", "differentValue");
        setField(modelC, "envEntryName", "entryA");
        setField(modelC, "scopeStr", "scopeA");

        // Objects with identical relevant state must have identical hash codes
        assertEquals("Hash codes should be equal for identical state", modelA.hashCode(), modelB.hashCode());

        // Changing any of the fields that participate in hashCode must affect the result
        assertNotEquals("Hash codes should differ when a participating field changes", modelA.hashCode(), modelC.hashCode());
    }

    /**
     * Utility that sets a (possibly private) field on the given object.
     *
     * @param target the object whose field should be modified
     * @param fieldName the name of the field
     * @param value the value to assign
     * @throws Exception if reflection fails
     */
    private static void setField(Object target, String fieldName, Object value) throws Exception {
        Field f = target.getClass().getDeclaredField(fieldName);
        f.setAccessible(true);
        f.set(target, value);
    }
}
