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

        // ---- condition field (String) ----
        Field conditionField = IfModel.class.getDeclaredField("condition");
        conditionField.setAccessible(true);
        conditionField.set(source, "sourceCondition");

        // ---- branchState field (enum) ----
        Field branchStateField = IfModel.class.getDeclaredField("branchState");
        branchStateField.setAccessible(true);
        // the field is an enum (IfModel.BranchState); use the enum constant TRUE for the source
        Class<?> branchStateEnum = branchStateField.getType();
        Object trueState = Enum.valueOf((Class<Enum>) branchStateEnum, "TRUE");
        branchStateField.set(source, trueState);

        // Prepare target IfModel with different initial values
        IfModel target = new IfModel();
        conditionField.set(target, "targetCondition");
        // use the enum constant FALSE for the target so that the mirror operation actually changes it
        Object falseState = Enum.valueOf((Class<Enum>) branchStateEnum, "FALSE");
        branchStateField.set(target, falseState);

        // Invoke the protected mirror method (accessible because test is in the same package)
        target.mirror(source);

        // Verify that the fields have been copied from source to target
        assertEquals("sourceCondition", conditionField.get(target));
        assertEquals(trueState, branchStateField.get(target));
    }
}
