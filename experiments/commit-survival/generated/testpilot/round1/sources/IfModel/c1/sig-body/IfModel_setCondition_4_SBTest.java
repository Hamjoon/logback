package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModel_setCondition_4_SBTest {

    @Test
    public void testSetCondition() {
        // Arrange: create an instance of IfModel
        IfModel ifModel = new IfModel();

        // Act & Assert: set a non‑null condition and verify it is stored correctly
        String firstCondition = "level == INFO";
        ifModel.setCondition(firstCondition);
        assertEquals("The condition should be set to the first value", firstCondition, ifModel.getCondition());

        // Act & Assert: change the condition and verify the new value overwrites the old one
        String secondCondition = "logger == \"com.example\"";
        ifModel.setCondition(secondCondition);
        assertEquals("The condition should be updated to the second value", secondCondition, ifModel.getCondition());

        // Act & Assert: set the condition to null and verify that the getter returns null
        ifModel.setCondition(null);
        assertNull("The condition should be null after setting null", ifModel.getCondition());
    }
}
