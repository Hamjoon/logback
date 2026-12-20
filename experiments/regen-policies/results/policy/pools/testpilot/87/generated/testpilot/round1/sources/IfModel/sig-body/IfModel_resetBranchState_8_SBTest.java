package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class IfModel_resetBranchState_8_SBTest {

    @Test
    public void testResetBranchState() {
        // Create a spy of IfModel so we can verify internal method calls
        IfModel ifModel = Mockito.spy(new IfModel());

        // Invoke the method under test
        ifModel.resetBranchState();

        // Verify that resetBranchState() delegated to setBranchState(null)
        Mockito.verify(ifModel).setBranchState(null);
    }
}
