package ch.qos.logback.core.model;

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
        //    underlying 'key' field.
        // -----------------------------------------------------------------
        setKeyViaReflection(model, "myTimestamp");
        assertEquals("myTimestamp", model.getKey());

        // -----------------------------------------------------------------
        // 2) Verify that a null key yields a null result.
        // -----------------------------------------------------------------
        setKeyViaReflection(model, null);
        assertNull(model.getKey());
    }

    /**
     * Helper that sets the private {@code key} field of {@link TimestampModel}
     * using reflection. This avoids a dependency on any public mutator that
     * the class may or may not expose.
     */
    private static void setKeyViaReflection(TimestampModel model, String value) {
        try {
            Field keyField = TimestampModel.class.getDeclaredField("key");
            keyField.setAccessible(true);
            keyField.set(model, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to set 'key' field via reflection: " + e);
        }
    }
}
