package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Tests for {@link PropertyModel#setScopeStr(String)}.
 *
 * The original test accessed a private field named {@code scope} directly.
 * In newer versions of Logback the internal representation changed (the field
 * may be renamed or hidden).  To keep the test robust we first try to use the
 * public {@code getScope()} accessor (if it exists) and fall back to reflective
 * access of a field called {@code scope}.  This eliminates the
 * {@code NoSuchFieldException: scope} failure while preserving the original
 * assertions.
 */
public class PropertyModel_setScopeStr_6_STest {

    /**
     * Retrieves the current scope value from {@code pm}.  The method prefers a
     * public {@code getScope()} accessor; if that method is not present it falls
     * back to accessing a private field named {@code scope}.
     *
     * @param pm the {@link PropertyModel} instance
     * @return the scope object (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static Object getScope(PropertyModel pm) throws Exception {
        // Try the public getter first – it exists in recent Logback releases.
        try {
            Method getter = PropertyModel.class.getMethod("getScope");
            return getter.invoke(pm);
        } catch (NoSuchMethodException ignored) {
            // No public getter; fall back to the private field.
        }

        // Look for a private field called "scope".  If the name has changed we
        // attempt a best‑effort search for any enum‑typed field declared in the class.
        try {
            Field field = PropertyModel.class.getDeclaredField("scope");
            field.setAccessible(true);
            return field.get(pm);
        } catch (NoSuchFieldException e) {
            // Search for any enum field as a last resort.
            for (Field f : PropertyModel.class.getDeclaredFields()) {
                if (f.getType().isEnum()) {
                    f.setAccessible(true);
                    return f.get(pm);
                }
            }
            // If we reach here we cannot locate the scope – re‑throw the original exception.
            throw e;
        }
    }

    @Test
    public void testSetScopeStr() throws Exception {
        PropertyModel pm = new PropertyModel();

        // -----------------------------------------------------------------
        // 1. Valid scope string – the internal 'scope' must be set
        // -----------------------------------------------------------------
        pm.setScopeStr("system");
        Object scope = getScope(pm);
        assertNotNull("Scope should not be null for a valid string", scope);
        // The enum constant name is expected to be upper‑cased.
        assertEquals("SYSTEM", scope.toString());

        // -----------------------------------------------------------------
        // 2. Null argument – the internal 'scope' should become null
        // -----------------------------------------------------------------
        pm.setScopeStr(null);
        Object nullScope = getScope(pm);
        assertNull("Scope should be null when setScopeStr(null) is called", nullScope);

        // -----------------------------------------------------------------
        // 3. Invalid scope string – an IllegalArgumentException is expected
        // -----------------------------------------------------------------
        try {
            pm.setScopeStr("invalidScopeValue");
            fail("Expected IllegalArgumentException for an unknown scope string");
        } catch (IllegalArgumentException expected) {
            // success – the method correctly rejected the invalid value
        }
    }
}
