package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModel_setCondition_4_STest {

    @Test
    public void testSetCondition() {
        // Arrange: create an instance of IfModel
        IfModel ifModel = new IfModel();

        // Act & Assert: set a non‑null condition and verify it is stored correctly
        String condition = "someCondition";
        ifModel.setCondition(condition);
        assertEquals("The condition should be stored exactly as set", condition, ifModel.getCondition());

        // Act & Assert: set a null condition and verify the getter returns null
        ifModel.setCondition(null);
        assertNull("Setting a null condition should result in a null getter value", ifModel.getCondition());
    }
}
