package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link IfModel#setCondition(String)}.
 */
public class IfModel_setCondition_4_STest {

    @Test
    public void testSetCondition() throws Exception {
        // Arrange
        IfModel ifModel = new IfModel();
        String expectedCondition = "someCondition";

        // Act
        ifModel.setCondition(expectedCondition);

        // Assert
        // Try to read the private field named "condition" via reflection.
        Field conditionField = IfModel.class.getDeclaredField("condition");
        conditionField.setAccessible(true);
        Object actual = conditionField.get(ifModel);
        assertEquals("The condition field should be set to the value passed to setCondition",
                     expectedCondition, actual);
    }
}
