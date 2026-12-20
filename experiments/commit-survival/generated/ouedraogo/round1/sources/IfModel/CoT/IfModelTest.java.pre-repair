package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class IfModelTest {

    /* ----------------------------------------------------------------------
     *  Public methods of IfModel (including inherited ones that are overridden)
     * ----------------------------------------------------------------------
     *
     * String getCondition()
     * void setCondition(String condition)
     *
     * IfModel.BranchState getBranchState()
     * void setBranchState(IfModel.BranchState state)
     *
     * void setBranchState(boolean booleanProxy)
     *
     * void resetBranchState()
     *
     * String toString()
     *
     * int hashCode()
     *
     * boolean equals(Object obj)
     */

    // ----------------------------------------------------------------------
    // Basic getter / setter tests
    // ----------------------------------------------------------------------
    @Test
    public void testConditionGetterSetter() {
        IfModel model = new IfModel();

        // default should be null
        assertNull(model.getCondition());

        // set a normal string
        String cond = "level == DEBUG";
        model.setCondition(cond);
        assertEquals(cond, model.getCondition());

        // set empty string
        model.setCondition("");
        assertEquals("", model.getCondition());

        // set null again
        model.setCondition(null);
        assertNull(model.getCondition());
    }

    @Test
    public void testBranchStateGetterSetterEnum() {
        IfModel model = new IfModel();

        // default should be null
        assertNull(model.getBranchState());

        // set each enum value and verify
        model.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertEquals(IfModel.BranchState.IF_BRANCH, model.getBranchState());

        model.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, model.getBranchState());

        model.setBranchState(IfModel.BranchState.IN_ERROR);
        assertEquals(IfModel.BranchState.IN_ERROR, model.getBranchState());

        // set null explicitly
        model.setBranchState((IfModel.BranchState) null);
        assertNull(model.getBranchState());
    }

    @Test
    public void testSetBranchStateWithBoolean() {
        IfModel model = new IfModel();

        model.setBranchState(true);
        assertEquals(IfModel.BranchState.IF_BRANCH, model.getBranchState());

        model.setBranchState(false);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, model.getBranchState());
    }

    @Test
    public void testResetBranchState() {
        IfModel model = new IfModel();

        model.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertNotNull(model.getBranchState());

        model.resetBranchState();
        assertNull(model.getBranchState());
    }

    // ----------------------------------------------------------------------
    // toString tests
    // ----------------------------------------------------------------------
    @Test
    public void testToStringWithCondition() {
        IfModel model = new IfModel();
        model.setCondition("someCondition");
        String expected = "IfModel [condition=\"someCondition\"]";
        assertEquals(expected, model.toString());
    }

    @Test
    public void testToStringWhenConditionIsNull() {
        IfModel model = new IfModel(); // condition is null by default
        String expected = "IfModel [condition=\"null\"]";
        assertEquals(expected, model.toString());
    }

    // ----------------------------------------------------------------------
    // equals() and hashCode() tests – covering normal, edge and error cases
    // ----------------------------------------------------------------------
    @Test
    public void testEqualsSameInstance() {
        IfModel model = new IfModel();
        assertTrue(model.equals(model));
    }

    @Test
    public void testEqualsNull() {
        IfModel model = new IfModel();
        assertFalse(model.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        IfModel model = new IfModel();
        Model other = new Model(); // plain Model, not an IfModel
        assertFalse(model.equals(other));
    }

    @Test
    public void testEqualsSameValues() {
        IfModel a = new IfModel();
        IfModel b = new IfModel();

        a.setCondition("cond");
        b.setCondition("cond");

        a.setBranchState(IfModel.BranchState.IF_BRANCH);
        b.setBranchState(IfModel.BranchState.IF_BRANCH);

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsDifferentCondition() {
        IfModel a = new IfModel();
        IfModel b = new IfModel();

        a.setCondition("cond1");
        b.setCondition("cond2");

        a.setBranchState(IfModel.BranchState.IF_BRANCH);
        b.setBranchState(IfModel.BranchState.IF_BRANCH);

        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentBranchState() {
        IfModel a = new IfModel();
        IfModel b = new IfModel();

        a.setCondition("cond");
        b.setCondition("cond");

        a.setBranchState(IfModel.BranchState.IF_BRANCH);
        b.setBranchState(IfModel.BranchState.ELSE_BRANCH);

        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsBothNullFields() {
        IfModel a = new IfModel(); // condition = null, branchState = null
        IfModel b = new IfModel(); // same defaults

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeConsistency() {
        IfModel model = new IfModel();
        int first = model.hashCode();
        int second = model.hashCode();
        assertEquals(first, second);

        model.setCondition("c");
        int afterCondition = model.hashCode();
        assertNotEquals(first, afterCondition);

        model.setBranchState(IfModel.BranchState.IN_ERROR);
        int afterBranch = model.hashCode();
        assertNotEquals(afterCondition, afterBranch);
    }

    // ----------------------------------------------------------------------
    // Edge case: setting branch state to null via the enum setter should not throw
    // ----------------------------------------------------------------------
    @Test
    public void testSetBranchStateNullDoesNotThrow() {
        IfModel model = new IfModel();
        // This should simply store null; no exception expected
        model.setBranchState((IfModel.BranchState) null);
        assertNull(model.getBranchState());
    }
}
