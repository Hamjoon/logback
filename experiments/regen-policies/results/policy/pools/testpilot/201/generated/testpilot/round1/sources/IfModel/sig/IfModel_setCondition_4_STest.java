package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class IfModel_setCondition_4_STest {

    @Test
    public void testSetCondition() {
        // create instance
        IfModel ifModel = new IfModel();

        // first, set a non‑null condition and verify the internal state
        String condition = "level == INFO";
        ifModel.setCondition(condition);
        try {
            Field conditionField = IfModel.class.getDeclaredField("condition");
            conditionField.setAccessible(true);
            Object storedValue = conditionField.get(ifModel);
            assertEquals("The condition should be stored correctly", condition, storedValue);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection error while checking non‑null condition: " + e);
        }

        // then, set a null condition and verify that the field is cleared
        ifModel.setCondition(null);
        try {
            Field conditionField = IfModel.class.getDeclaredField("condition");
            conditionField.setAccessible(true);
            Object storedValue = conditionField.get(ifModel);
            assertNull("The condition should be null after setting null", storedValue);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection error while checking null condition: " + e);
        }
    }
}
