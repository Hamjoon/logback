package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IfModel_getBranchState_5_SBTest {

    @Test
    public void testGetBranchState() {
        // Create an instance of IfModel
        IfModel ifModel = new IfModel();

        // Verify the default state is null (or whatever the default is)
        assertThat(ifModel.getBranchState(), is(nullValue()));

        // Obtain the enum constants of BranchState dynamically
        IfModel.BranchState[] states = IfModel.BranchState.values();
        assertTrue("BranchState enum should contain at least two values", states.length >= 2);

        // Use the first enum constant
        IfModel.BranchState firstState = states[0];
        ifModel.setBranchState(firstState);
        assertThat(ifModel.getBranchState(), is(firstState));

        // Use the second enum constant
        IfModel.BranchState secondState = states[1];
        ifModel.setBranchState(secondState);
        assertThat(ifModel.getBranchState(), is(secondState));
    }
}
