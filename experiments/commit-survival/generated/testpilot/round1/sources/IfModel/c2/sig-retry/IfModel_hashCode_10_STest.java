package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link IfModel#hashCode()}.
 */
public class IfModel_hashCode_10_STest {

    @Test
    public void testHashCode() throws Exception {
        // Create a fresh IfModel instance and capture its hash code.
        IfModel model = new IfModel();
        int hashWithoutCondition = model.hashCode();

        // The hash code must be stable for the same object state.
        assertEquals("hashCode should be consistent on successive calls",
                hashWithoutCondition, model.hashCode());

        // Introduce a condition via reflection (to avoid dependence on the concrete ConditionModel class)
        // and verify that the hash code changes, proving that the condition field participates in the hash calculation.
        Field conditionField = IfModel.class.getDeclaredField("condition");
        conditionField.setAccessible(true);
        Object mockCondition = new Object(); // any object will do
        conditionField.set(model, mockCondition);
        int hashWithCondition = model.hashCode();

        assertNotEquals("hashCode should change after setting a condition",
                hashWithoutCondition, hashWithCondition);

        // Setting the same condition again must not further change the hash code.
        conditionField.set(model, mockCondition);
        assertEquals("hashCode should remain the same when the same condition is set again",
                hashWithCondition, model.hashCode());
    }
}
