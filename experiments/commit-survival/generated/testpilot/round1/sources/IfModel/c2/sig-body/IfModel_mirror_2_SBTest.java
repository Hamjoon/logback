package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class IfModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // Prepare source IfModel with distinct values
        IfModel source = new IfModel();
        Field conditionField = IfModel.class.getDeclaredField("condition");
        conditionField.setAccessible(true);
        conditionField.set(source, "sourceCondition");

        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        branchStateField.setBoolean(source, true);

        // Prepare target IfModel with different initial values
        IfModel target = new IfModel();
        conditionField.set(target, "targetCondition");
        branchStateField.setBoolean(target, false);

        // Invoke the protected mirror method (accessible because test is in the same package)
        target.mirror(source);

        // Verify that the fields have been copied from source to target
        assertEquals("sourceCondition", conditionField.get(target));
        assertTrue(branchStateField.getBoolean(target));
    }
}
