package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests the {@link IfModel#toString()} implementation.
 */
public class IfModel_toString_9_SBTest {

    @Test
    public void testToString() throws Exception {
        // Arrange: create an IfModel instance and inject a test condition value.
        IfModel ifModel = new IfModel();

        // The 'condition' field is package‑private in the original source; we set it via reflection
        // to avoid depending on any specific setter API.
        Field conditionField = IfModel.class.getDeclaredField("condition");
        conditionField.setAccessible(true);
        String testCondition = "myTestCondition";
        conditionField.set(ifModel, testCondition);

        // Act: obtain the string representation.
        String result = ifModel.toString();

        // Assert: the format must match the contract defined in the source comment.
        String expected = "IfModel [condition=\"" + testCondition + "\"]";
        assertEquals("IfModel#toString() did not produce the expected format", expected, result);
    }
}
