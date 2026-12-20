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
    public void testSetCondition() throws Exception {
        // Arrange
        IfModel ifModel = new IfModel();
        String expectedCondition = "someCondition";

        // Act
        ifModel.setCondition(expectedCondition);

        // Assert – verify the private field was updated
        Field conditionField = IfModel.class.getDeclaredField("condition");
        conditionField.setAccessible(true);
        Object actual = conditionField.get(ifModel);
        assertEquals("Condition should be set to the supplied value", expectedCondition, actual);

        // Act – set to null and verify
        ifModel.setCondition(null);
        Object afterNull = conditionField.get(ifModel);
        assertNull("Condition should be null after setting null", afterNull);
    }
}
