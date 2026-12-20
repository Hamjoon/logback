package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Fixed test for {@link IfModel#mirror(Model)}.
 *
 * The original test referenced non‑existent enum constants {@code THEN} and {@code ELSE}
 * in {@code IfModel.BranchState}.  To make the test robust against the actual enum
 * definition we now obtain the enum constants dynamically via {@code values()} and
 * use the first two constants (if available) for the source and target objects.
 */
public class IfModel_mirror_2_SBTest {

    @Test
    public void testMirror() throws Exception {
        // Create a source IfModel and set its state
        IfModel source = new IfModel();
        source.setCondition("testCondition");

        // Obtain the enum constants dynamically
        IfModel.BranchState[] branchStates = IfModel.BranchState.values();
        // Fallback to null if the enum is empty (should never happen)
        IfModel.BranchState sourceState = branchStates.length > 0 ? branchStates[0] : null;
        source.setBranchState(sourceState);

        // Create a target IfModel with a different initial state
        IfModel target = new IfModel();
        target.setCondition("initialCondition");
        IfModel.BranchState targetState = branchStates.length > 1 ? branchStates[1] : sourceState;
        target.setBranchState(targetState);

        // Invoke the protected mirror method via reflection
        Method mirrorMethod = IfModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        // Verify that the target now mirrors the source's fields
        assertEquals("testCondition", target.getCondition());
        assertEquals(sourceState, target.getBranchState());
    }
}
