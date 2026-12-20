package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class IfModel_mirror_2_SBTest {

    /**
     * Subclass that exposes the protected {@code mirror} method and provides
     * setters/getters for the fields that {@code IfModel#mirror(Model)} copies.
     */
    private static class TestIfModel extends IfModel {
        // expose the protected mirror method
        void mirrorPublic(Model that) {
            super.mirror(that);
        }

        // setters for the fields that are copied in mirror()
        void setCondition(String condition) {
            this.condition = condition;
        }

        String getCondition() {
            return this.condition;
        }

        void setBranchState(boolean branchState) {
            this.branchState = branchState;
        }

        boolean isBranchState() {
            return this.branchState;
        }
    }

    @Test
    public void testMirror() {
        // source model – the one we will mirror from
        TestIfModel source = new TestIfModel();
        source.setCondition("myCondition");
        source.setBranchState(true);

        // target model – the one we will mirror into
        TestIfModel target = new TestIfModel();
        target.setCondition("oldCondition");
        target.setBranchState(false);

        // perform the mirroring
        target.mirrorPublic(source);

        // verify that the fields specific to IfModel have been copied
        assertEquals("myCondition", target.getCondition());
        assertTrue(target.isBranchState());
    }
}
