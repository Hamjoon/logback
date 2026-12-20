package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModel_getCondition_3_STest {

    @Test
    public void testGetCondition() {
        // Create a fresh instance – the condition should be null by default.
        IfModel model = new IfModel();
        assertNull("Condition should be null before it is set", model.getCondition());

        // Define a sample condition and set it on the model.
        String expectedCondition = "level == INFO";
        model.setCondition(expectedCondition);

        // Verify that getCondition returns the value that was set.
        assertEquals("getCondition() should return the value set via setCondition()", 
                     expectedCondition, model.getCondition());
    }
}
