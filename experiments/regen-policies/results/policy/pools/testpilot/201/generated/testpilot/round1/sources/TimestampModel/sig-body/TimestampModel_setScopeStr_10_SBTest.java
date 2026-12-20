package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link TimestampModel#setScopeStr(String)}.
 */
public class TimestampModel_setScopeStr_10_SBTest {

    @Test
    public void testSetScopeStr() throws Exception {
        TimestampModel model = new TimestampModel();

        // normal value
        String normal = "myScope";
        model.setScopeStr(normal);
        assertEquals("The scopeStr should be set to the normal value", normal, getPrivateField(model, "scopeStr"));

        // empty string
        String empty = "";
        model.setScopeStr(empty);
        assertEquals("The scopeStr should be set to the empty string", empty, getPrivateField(model, "scopeStr"));

        // null value
        model.setScopeStr(null);
        assertNull("The scopeStr should be null after setting null", getPrivateField(model, "scopeStr"));
    }

    /**
     * Utility to read a private field via reflection.
     */
    @SuppressWarnings("unchecked")
    private static <T> T getPrivateField(Object target, String fieldName) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        return (T) field.get(target);
    }
}
