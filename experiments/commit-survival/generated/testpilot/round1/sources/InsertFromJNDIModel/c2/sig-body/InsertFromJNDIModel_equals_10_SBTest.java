package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests the {@link InsertFromJNDIModel#equals(Object)} implementation.
 */
public class InsertFromJNDIModel_equals_10_SBTest {

    @Test
    public void testEquals() {
        // create two instances with identical state
        InsertFromJNDIModel m1 = new InsertFromJNDIModel();
        InsertFromJNDIModel m2 = new InsertFromJNDIModel();

        // set private fields via reflection (as, envEntryName, scopeStr)
        setField(m1, "as", "myAlias");
        setField(m1, "envEntryName", "java:comp/env/jndiName");
        setField(m1, "scopeStr", "session");

        setField(m2, "as", "myAlias");
        setField(m2, "envEntryName", "java:comp/env/jndiName");
        setField(m2, "scopeStr", "session");

        // reflexive
        assertTrue("Object must be equal to itself", m1.equals(m1));

        // symmetric and logical equality
        assertTrue("Objects with same field values must be equal", m1.equals(m2));
        assertTrue("Equality must be symmetric", m2.equals(m1));

        // null comparison
        assertFalse("Object must not be equal to null", m1.equals(null));

        // different class comparison
        assertFalse("Object must not be equal to an instance of another class", m1.equals(new Object()));

        // change one field and verify inequality
        InsertFromJNDIModel m3 = new InsertFromJNDIModel();
        setField(m3, "as", "differentAlias");
        setField(m3, "envEntryName", "java:comp/env/jndiName");
        setField(m3, "scopeStr", "session");
        assertFalse("Objects differing in 'as' must not be equal", m1.equals(m3));

        // change another field and verify inequality
        InsertFromJNDIModel m4 = new InsertFromJNDIModel();
        setField(m4, "as", "myAlias");
        setField(m4, "envEntryName", "differentEntry");
        setField(m4, "scopeStr", "session");
        assertFalse("Objects differing in 'envEntryName' must not be equal", m1.equals(m4));

        // change the last field and verify inequality
        InsertFromJNDIModel m5 = new InsertFromJNDIModel();
        setField(m5, "as", "myAlias");
        setField(m5, "envEntryName", "java:comp/env/jndiName");
        setField(m5, "scopeStr", "differentScope");
        assertFalse("Objects differing in 'scopeStr' must not be equal", m1.equals(m5));
    }

    /**
     * Utility to set a private field via reflection.
     */
    private static void setField(Object target, String fieldName, Object value) {
        try {
            Field f = target.getClass().getDeclaredField(fieldName);
            f.setAccessible(true);
            f.set(target, value);
        } catch (NoSuchFieldException e) {
            // If the field is declared in a superclass, walk the hierarchy
            Class<?> cls = target.getClass().getSuperclass();
            while (cls != null) {
                try {
                    Field f = cls.getDeclaredField(fieldName);
                    f.setAccessible(true);
                    f.set(target, value);
                    return;
                } catch (NoSuchFieldException ignored) {
                    cls = cls.getSuperclass();
                }
            }
            throw new RuntimeException("Field '" + fieldName + "' not found in class hierarchy.", e);
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
}
