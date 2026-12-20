package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class IfModel_setCondition_4_SBTest {

    @Test
    public void testSetCondition() throws Exception {
        // Arrange
        IfModel ifModel = new IfModel();

        // Act & Assert 1: set a non‑null condition and verify the internal state
        String condition1 = "debug == true";
        ifModel.setCondition(condition1);

        // Use reflection because IfModel does not expose a public getter for the condition field
        Field conditionField = IfModel.class.getDeclaredField("condition");
        conditionField.setAccessible(true);
        Object storedValue1 = conditionField.get(ifModel);
        assertEquals("The condition should be stored exactly as provided", condition1, storedValue1);

        // Act & Assert 2: set a null condition and verify the internal state becomes null
        ifModel.setCondition(null);
        Object storedValue2 = conditionField.get(ifModel);
        assertNull("Setting a null condition should result in a null field value", storedValue2);
    }
}
