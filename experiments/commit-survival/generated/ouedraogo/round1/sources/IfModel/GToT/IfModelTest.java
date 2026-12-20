package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.conditional.IfModel.BranchState;
import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IfModelTest {

    /* ----------------------------------------------------------------------
     *  Helper methods
     * ---------------------------------------------------------------------- */
    private IfModel createDefaultIfModel() {
        IfModel im = new IfModel();
        im.setCondition("defaultCondition");
        im.setBranchState(BranchState.IF_BRANCH);
        return im;
    }

    /* ----------------------------------------------------------------------
     *  Public method signatures extracted from IfModel
     * ---------------------------------------------------------------------- *
     *
     * public String getCondition()
     * public void setCondition(String condition)
     * public BranchState getBranchState()
     * public void setBranchState(BranchState state)
     * public void setBranchState(boolean booleanProxy)
     * public void resetBranchState()
     * public String toString()
     * public int hashCode()
     * public boolean equals(Object obj)
     */

    /* ----------------------------------------------------------------------
     *  Basic functionality tests
     * ---------------------------------------------------------------------- */

    @Test
    public void testGetSetCondition() {
        IfModel model = new IfModel();
        assertNull("Initial condition should be null", model.getCondition());

        String cond = "someCondition";
        model.setCondition(cond);
        assertEquals("Condition should be set correctly", cond, model.getCondition());

        // Edge case: empty string
        model.setCondition("");
        assertEquals("Condition should accept empty string", "", model.getCondition());

        // Edge case: null
        model.setCondition(null);
        assertNull("Condition should be null after setting null", model.getCondition());
    }

    @Test
    public void testGetSetBranchStateEnum() {
        IfModel model = new IfModel();
        assertNull("Initial branchState should be null", model.getBranchState());

        model.setBranchState(BranchState.IF_BRANCH);
        assertEquals("BranchState should be IF_BRANCH", BranchState.IF_BRANCH, model.getBranchState());

        model.setBranchState(BranchState.ELSE_BRANCH);
        assertEquals("BranchState should be ELSE_BRANCH", BranchState.ELSE_BRANCH, model.getBranchState());

        model.setBranchState(BranchState.IN_ERROR);
        assertEquals("BranchState should be IN_ERROR", BranchState.IN_ERROR, model.getBranchState());

        // Edge case: null
        model.setBranchState((BranchState) null);
        assertNull("BranchState should be null after setting null", model.getBranchState());
    }

    @Test
    public void testSetBranchStateBoolean() {
        IfModel model = new IfModel();

        model.setBranchState(true);
        assertEquals("Boolean true should map to IF_BRANCH", BranchState.IF_BRANCH, model.getBranchState());

        model.setBranchState(false);
        assertEquals("Boolean false should map to ELSE_BRANCH", BranchState.ELSE_BRANCH, model.getBranchState());
    }

    @Test
    public void testResetBranchState() {
        IfModel model = new IfModel();
        model.setBranchState(BranchState.IN_ERROR);
        assertNotNull("BranchState should be non‑null before reset", model.getBranchState());

        model.resetBranchState();
        assertNull("BranchState should be null after reset", model.getBranchState());
    }

    @Test
    public void testToString() {
        IfModel model = new IfModel();
        model.setCondition("myCondition");
        String str = model.toString();

        // Expected format: ClassSimpleName [condition="myCondition"]
        assertThat(str, startsWith("IfModel [condition=\""));
        assertThat(str, endsWith("\"]"));
        assertThat(str, containsString("myCondition"));
    }

    /* ----------------------------------------------------------------------
     *  Equality and hashCode tests (including edge cases)
     * ---------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode_SameObject() {
        IfModel model = createDefaultIfModel();
        assertTrue("Object must be equal to itself", model.equals(model));
        assertEquals("hashCode must be consistent with equals", model.hashCode(), model.hashCode());
    }

    @Test
    public void testEqualsAndHashCode_EqualObjects() {
        IfModel m1 = createDefaultIfModel();
        IfModel m2 = createDefaultIfModel();

        assertTrue("Two distinct objects with same state must be equal", m1.equals(m2));
        assertTrue("Equality must be symmetric", m2.equals(m1));
        assertEquals("Equal objects must have same hashCode", m1.hashCode(), m2.hashCode());
    }

    @Test
    public void testEquals_DifferentCondition() {
        IfModel m1 = createDefaultIfModel();
        IfModel m2 = createDefaultIfModel();
        m2.setCondition("differentCondition");

        assertFalse("Objects with different condition must not be equal", m1.equals(m2));
    }

    @Test
    public void testEquals_DifferentBranchState() {
        IfModel m1 = createDefaultIfModel();
        IfModel m2 = createDefaultIfModel();
        m2.setBranchState(BranchState.ELSE_BRANCH);

        assertFalse("Objects with different branchState must not be equal", m1.equals(m2));
    }

    @Test
    public void testEquals_NullAndOtherClass() {
        IfModel model = createDefaultIfModel();

        assertFalse("Object must not be equal to null", model.equals(null));
        assertFalse("Object must not be equal to an instance of different class", model.equals("someString"));
    }

    @Test
    public void testEquals_WithNullFields() {
        // Both condition and branchState are null
        IfModel m1 = new IfModel();
        IfModel m2 = new IfModel();

        assertTrue("Both objects have null fields -> should be equal", m1.equals(m2));
        assertEquals("HashCodes must match for equal objects", m1.hashCode(), m2.hashCode());

        // One has condition set, the other not
        m1.setCondition("cond");
        assertFalse("Objects differ by condition (null vs non‑null) -> not equal", m1.equals(m2));

        // Reset and differ by branchState
        m1.setCondition(null);
        m1.setBranchState(BranchState.IF_BRANCH);
        assertFalse("Objects differ by branchState (null vs non‑null) -> not equal", m1.equals(m2));
    }

    /* ----------------------------------------------------------------------
     *  Interaction with inherited Model methods (basic sanity checks)
     * ---------------------------------------------------------------------- */

    @Test
    public void testModelTagPropagation() {
        IfModel model = new IfModel();
        model.setTag("myTag");
        assertEquals("Tag should be stored correctly", "myTag", model.getTag());

        // Ensure that tag does not affect equals/hashCode of IfModel
        IfModel other = createDefaultIfModel();
        other.setTag("differentTag");
        assertTrue("Tag should not influence equality", model.equals(other));
    }

    @Test
    public void testSubModelManagement() {
        IfModel parent = new IfModel();
        Model child = new Model(); // using the concrete Model class directly
        parent.addSubModel(child);

        assertEquals("SubModels list size should be 1 after addition", 1, parent.getSubModels().size());
        assertSame("Stored submodel must be the same instance added", child, parent.getSubModels().get(0));
    }
}
