package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link IfModel#getCondition()}.
 */
public class IfModel_getCondition_3_SBTest {

    @Test
    public void testGetCondition() throws Exception {
        // 1. Verify the default value (should be null)
        IfModel defaultModel = new IfModel();
        assertNull("Condition should be null when not set", defaultModel.getCondition());

        // 2. Set the private 'condition' field via reflection and verify the getter returns it
        IfModel model = new IfModel();
        String expected = "myTestCondition";

        Field conditionField = IfModel.class.getDeclaredField("condition");
        conditionField.setAccessible(true);
        conditionField.set(model, expected);

        assertEquals("Getter should return the value set via reflection", expected, model.getCondition());
    }
}
