package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link PropertyModel#hashCode()}.
 */
public class PropertyModel_hashCode_11_SBTest {

    /**
     * Verifies that two {@link PropertyModel} instances with identical field values
     * produce the same hash code, and that changing a field changes the hash code.
     */
    @Test
    public void testHashCode() throws Exception {
        // first instance
        PropertyModel p1 = new PropertyModel();
        setField(p1, "file", "config.xml");
        setField(p1, "resource", "classpath:logback.xml");
        setField(p1, "scopeStr", "context");
        setField(p1, "value", "someValue");

        // second instance – identical values
        PropertyModel p2 = new PropertyModel();
        setField(p2, "file", "config.xml");
        setField(p2, "resource", "classpath:logback.xml");
        setField(p2, "scopeStr", "context");
        setField(p2, "value", "someValue");

        // hash codes must be equal for equal state
        assertEquals("Hash codes should be equal for identical PropertyModel objects",
                     p1.hashCode(), p2.hashCode());

        // mutate one field in the second instance
        setField(p2, "value", "differentValue");

        // hash codes should now differ
        assertNotEquals("Hash codes should differ after changing a field",
                        p1.hashCode(), p2.hashCode());
    }

    /**
     * Helper that sets a private field on {@link PropertyModel} via reflection.
     *
     * @param target the PropertyModel instance
     * @param fieldName the name of the field to set
     * @param value the value to assign
     * @throws Exception if reflection fails
     */
    private static void setField(PropertyModel target, String fieldName, String value) throws Exception {
        Field field = PropertyModel.class.getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}
