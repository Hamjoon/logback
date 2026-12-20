package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class IfModel_getCondition_3_STest {

    @Test
    public void testGetCondition() throws Exception {
        // Create an instance and set the private 'condition' field via reflection
        IfModel modelWithCondition = new IfModel();
        Field conditionField = IfModel.class.getDeclaredField("condition");
        conditionField.setAccessible(true);
        String expected = "debug == true";
        conditionField.set(modelWithCondition, expected);

        // Verify that getCondition() returns the value we set
        assertEquals("The condition should match the value set via reflection",
                     expected, modelWithCondition.getCondition());

        // Verify the default state (no condition set) returns null
        IfModel modelWithoutCondition = new IfModel();
        assertNull("When no condition is set, getCondition() should return null",
                   modelWithoutCondition.getCondition());
    }
}
