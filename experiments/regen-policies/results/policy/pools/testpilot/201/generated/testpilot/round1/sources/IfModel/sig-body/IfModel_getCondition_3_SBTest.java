package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModel_getCondition_3_SBTest {

    @Test
    public void testGetCondition() {
        // Create a fresh instance – the condition should be null by default.
        IfModel ifModel = new IfModel();
        assertNull("Condition should be null before it is set", ifModel.getCondition());

        // Set a concrete condition and verify that the getter returns the same value.
        String expectedCondition = "someCondition";
        ifModel.setCondition(expectedCondition);
        assertEquals("Getter should return the condition that was set", expectedCondition, ifModel.getCondition());

        // Change the reference to ensure the stored value is independent of external modifications.
        expectedCondition = "anotherCondition";
        assertNotEquals("Getter should still return the original condition after external change",
                expectedCondition, ifModel.getCondition());
    }
}
