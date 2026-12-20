package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModel_getCondition_3_SBTest {

    @Test
    public void testGetCondition() {
        // Verify default state (no condition set)
        IfModel defaultModel = new IfModel();
        assertNull("Condition should be null when not set", defaultModel.getCondition());

        // Set a condition and verify the getter returns the same value
        IfModel model = new IfModel();
        String expectedCondition = "someConditionExpression";
        model.setCondition(expectedCondition);
        assertEquals("Getter should return the condition that was set", expectedCondition, model.getCondition());
    }
}
