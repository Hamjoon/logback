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
        // Arrange: create an IfModel instance and inject a condition value.
        IfModel ifModel = new IfModel();

        // The IfModel class does not expose a public setter for the condition field,
        // so we use reflection to set the private field directly.
        Field conditionField = IfModel.class.getDeclaredField("condition");
        conditionField.setAccessible(true);
        String expectedCondition = "myTestCondition";
        conditionField.set(ifModel, expectedCondition);

        // Act: retrieve the condition via the public getter.
        String actualCondition = ifModel.getCondition();

        // Assert: the getter should return the value we injected.
        assertEquals("The condition returned by getCondition() should match the injected value.",
                     expectedCondition, actualCondition);
    }
}
