package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModel_toString_9_SBTest {

    @Test
    public void testToString() {
        // Arrange: create an IfModel and set a known condition
        IfModel ifModel = new IfModel();
        String conditionValue = "myCondition";
        ifModel.setCondition(conditionValue);

        // Act: invoke toString()
        String actual = ifModel.toString();

        // Assert: verify the format matches the implementation contract
        String expected = "IfModel [condition=\"" + conditionValue + "\"]";
        assertEquals("IfModel.toString() should return the expected format", expected, actual);
    }
}
