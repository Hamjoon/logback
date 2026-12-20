package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_setScopeStr_10_SBTest {

    @Test
    public void testSetScopeStr() {
        TimestampModel model = new TimestampModel();

        // Verify normal string assignment
        String testScope = "testScope";
        model.setScopeStr(testScope);
        try {
            java.lang.reflect.Field field = TimestampModel.class.getDeclaredField("scopeStr");
            field.setAccessible(true);
            Object value = field.get(model);
            assertEquals("The scopeStr field should contain the value set via setScopeStr()", testScope, value);
        } catch (Exception e) {
            fail("Reflection failed while checking non‑null value: " + e);
        }

        // Verify null assignment
        model.setScopeStr(null);
        try {
            java.lang.reflect.Field field = TimestampModel.class.getDeclaredField("scopeStr");
            field.setAccessible(true);
            Object value = field.get(model);
            assertNull("The scopeStr field should be null after setting null via setScopeStr()", value);
        } catch (Exception e) {
            fail("Reflection failed while checking null value: " + e);
        }
    }
}
