package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link IfModel#setCondition(String)}.
 *
 * The test verifies that the condition supplied to {@code setCondition}
 * is stored correctly and can be retrieved via the corresponding getter
 * (if it exists). It also checks the handling of a {@code null} argument.
 *
 * The test uses reflection so it works both when {@code getCondition()}
 * is present and when it is not.
 */
public class IfModel_setCondition_4_STest {

    @Test
    public void testSetCondition() throws Exception {
        // Arrange
        IfModel ifModel = new IfModel();

        // -------------------------------------------------
        // 1) Store a non‑null condition and verify it
        // -------------------------------------------------
        String condition = "someCondition == true";
        ifModel.setCondition(condition);

        // Try to read the value via a public getter if it exists,
        // otherwise fall back to direct field access.
        Object storedValue;
        try {
            // Look for a method named getCondition()
            java.lang.reflect.Method getter = IfModel.class.getMethod("getCondition");
            storedValue = getter.invoke(ifModel);
        } catch (NoSuchMethodException e) {
            // No getter – read the private field directly
            java.lang.reflect.Field field = IfModel.class.getDeclaredField("condition");
            field.setAccessible(true);
            storedValue = field.get(ifModel);
        }

        assertEquals("The condition should be stored unchanged", condition, storedValue);

        // -------------------------------------------------
        // 2) Store a null condition and verify it
        // -------------------------------------------------
        ifModel.setCondition(null);

        try {
            java.lang.reflect.Method getter = IfModel.class.getMethod("getCondition");
            storedValue = getter.invoke(ifModel);
        } catch (NoSuchMethodException e) {
            java.lang.reflect.Field field = IfModel.class.getDeclaredField("condition");
            field.setAccessible(true);
            storedValue = field.get(ifModel);
        }

        assertNull("A null condition should be stored as null", storedValue);
    }
}
