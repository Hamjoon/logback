package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class IfModel_getCondition_3_STest {

    @Test
    public void testGetCondition() throws Exception {
        // Create a fresh instance – the condition should be null by default.
        IfModel model = new IfModel();
        assertNull("Condition should be null before it is set", model.getCondition());

        // Use reflection to inject a value into the private 'condition' field.
        Field conditionField = IfModel.class.getDeclaredField("condition");
        conditionField.setAccessible(true);
        String expected = "someCondition == true";
        conditionField.set(model, expected);

        // Verify that the getter returns the value we injected.
        assertEquals("Getter should return the value set via reflection",
                     expected, model.getCondition());
    }
}
