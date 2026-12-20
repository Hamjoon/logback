package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

public class IfModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // Create a source IfModel and set its state
        IfModel source = new IfModel();
        source.setCondition("testCondition");
        source.setBranchState(IfModel.BranchState.THEN);

        // Create a target IfModel with different initial values
        IfModel target = new IfModel();
        target.setCondition("initialCondition");
        target.setBranchState(IfModel.BranchState.ELSE);

        // Invoke the protected mirror method via reflection
        Method mirrorMethod = IfModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        // Verify that the target now mirrors the source's fields
        assertEquals("testCondition", target.getCondition());
        assertEquals(IfModel.BranchState.THEN, target.getBranchState());
    }
}
