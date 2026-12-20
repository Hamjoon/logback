package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link IfModel#setCondition(String)}.
 */
public class IfModel_setCondition_4_SBTest {

    @Test
    public void testSetCondition() {
        // Arrange
        IfModel ifModel = new IfModel();
        String expected = "someCondition";

        // Act – set a non‑null condition
        ifModel.setCondition(expected);

        // Assert – the private field 'condition' must contain the value we set
        try {
            Field conditionField = IfModel.class.getDeclaredField("condition");
            conditionField.setAccessible(true);
            Object actual = conditionField.get(ifModel);
            assertEquals("Condition should be set to the supplied value", expected, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access 'condition' field via reflection: " + e);
        }

        // Act – set a null condition
        ifModel.setCondition(null);

        // Assert – the field should now be null
        try {
            Field conditionField = IfModel.class.getDeclaredField("condition");
            conditionField.setAccessible(true);
            Object actual = conditionField.get(ifModel);
            assertNull("Condition should be null after setting null", actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Unable to access 'condition' field via reflection: " + e);
        }
    }
}
