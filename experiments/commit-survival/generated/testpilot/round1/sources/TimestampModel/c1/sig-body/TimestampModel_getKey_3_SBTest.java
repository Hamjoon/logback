package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#getKey()}.
 */
public class TimestampModel_getKey_3_SBTest {

    @Test
    public void testGetKey() {
        TimestampModel model = new TimestampModel();

        // -----------------------------------------------------------------
        // 1) Verify that getKey() returns the value that is stored in the
        //    underlying 'name' field.
        // -----------------------------------------------------------------
        setNameViaReflection(model, "myTimestamp");
        assertEquals("myTimestamp", model.getKey());

        // -----------------------------------------------------------------
        // 2) Verify that a null name yields a null key.
        // -----------------------------------------------------------------
        setNameViaReflection(model, null);
        assertNull(model.getKey());
    }

    /**
     * Helper that sets the private {@code name} field of {@link TimestampModel}
     * using reflection. This avoids a dependency on any public mutator that
     * the class may or may not expose.
     */
    private static void setNameViaReflection(TimestampModel model, String value) {
        try {
            Field nameField = TimestampModel.class.getDeclaredField("name");
            nameField.setAccessible(true);
            nameField.set(model, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to set 'name' field via reflection: " + e);
        }
    }
}
