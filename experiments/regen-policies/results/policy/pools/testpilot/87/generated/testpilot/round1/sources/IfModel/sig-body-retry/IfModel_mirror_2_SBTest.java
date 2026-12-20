package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.conditional.BranchState;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModel_mirror_2_SBTest {

    /**
     * Subclass that only exposes the protected {@code mirror} method.
     * The public setters/getters for {@code condition} and {@code branchState}
     * are already defined in {@link IfModel}, so we reuse them.
     */
    private static class TestIfModel extends IfModel {
        // expose the protected mirror method
        void mirrorPublic(Model that) {
            super.mirror(that);
        }
    }

    @Test
    public void testMirror() {
        // source model – the one we will mirror from
        TestIfModel source = new TestIfModel();
        source.setCondition("myCondition");
        source.setBranchState(BranchState.TRUE);

        // target model – the one we will mirror into
        TestIfModel target = new TestIfModel();
        target.setCondition("oldCondition");
        target.setBranchState(BranchState.FALSE);

        // perform the mirroring
        target.mirrorPublic(source);

        // verify that the fields specific to IfModel have been copied
        assertEquals("myCondition", target.getCondition());
        assertEquals(BranchState.TRUE, target.getBranchState());
    }
}
