package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModel_toString_9_SBTest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create an IfModel instance and set its private 'condition' field.
        IfModel model = new IfModel();
        java.lang.reflect.Field conditionField = IfModel.class.getDeclaredField("condition");
        conditionField.setAccessible(true);
        conditionField.set(model, "someCondition");

        // Act: obtain the string representation.
        String actual = model.toString();

        // Assert: verify the format matches the implementation contract.
        String expected = "IfModel [condition=\"someCondition\"]";
        assertEquals(expected, actual);
    }
}
