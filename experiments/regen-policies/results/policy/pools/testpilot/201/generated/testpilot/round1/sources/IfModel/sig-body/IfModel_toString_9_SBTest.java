package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModel_toString_9_SBTest {

    @Test
    public void testToString() {
        // Test with a non‑null condition
        IfModel model = new IfModel();
        model.setCondition("myCondition");
        String expected = "IfModel [condition=\"myCondition\"]";
        assertEquals(expected, model.toString());

        // Test with a null condition (explicitly set to null)
        IfModel nullModel = new IfModel();
        nullModel.setCondition(null);
        String expectedNull = "IfModel [condition=\"null\"]";
        assertEquals(expectedNull, nullModel.toString());
    }
}
