package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IfModelTest {

    /*** 1. Public method signatures extracted from IfModel ***/
    // public String getCondition()
    // public void setCondition(String condition)
    // public IfModel.BranchState getBranchState()
    // public void setBranchState(IfModel.BranchState state)
    // public void setBranchState(boolean booleanProxy)
    // public void resetBranchState()
    // public String toString()
    // public int hashCode()
    // public boolean equals(Object obj)

    /*** 2. Basic functionality tests ***/

    @Test
    public void testGetSetCondition() {
        IfModel model = new IfModel();
        assertNull("Initial condition should be null", model.getCondition());

        String cond = "someCondition";
        model.setCondition(cond);
        assertEquals("Condition should be set correctly", cond, model.getCondition());

        // Edge case: set to null explicitly
        model.setCondition(null);
        assertNull("Condition should be null after setting null", model.getCondition());
    }

    @Test
    public void testGetSetBranchStateEnum() {
        IfModel model = new IfModel();

        // initial state is null
        assertNull("Initial branchState should be null", model.getBranchState());

        // set each enum value and verify
        for (IfModel.BranchState state : IfModel.BranchState.values()) {
            model.setBranchState(state);
            assertEquals("BranchState should be set to " + state, state, model.getBranchState());
        }

        // explicit null reset via setter
        model.setBranchState((IfModel.BranchState) null);
        assertNull("BranchState should be null after setting null", model.getBranchState());
    }

    @Test
    public void testSetBranchStateBoolean() {
        IfModel model = new IfModel();

        model.setBranchState(true);
        assertEquals("Boolean true should map to IF_BRANCH",
                IfModel.BranchState.IF_BRANCH, model.getBranchState());

        model.setBranchState(false);
        assertEquals("Boolean false should map to ELSE_BRANCH",
                IfModel.BranchState.ELSE_BRANCH, model.getBranchState());
    }

    @Test
    public void testResetBranchState() {
        IfModel model = new IfModel();
        model.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertNotNull("BranchState should be non‑null before reset", model.getBranchState());

        model.resetBranchState();
        assertNull("BranchState should be null after reset", model.getBranchState());
    }

    @Test
    public void testToString() {
        IfModel model = new IfModel();
        // condition is null
        String expectedNull = "IfModel [condition=\"null\"]";
        assertEquals("toString with null condition", expectedNull, model.toString());

        // set a concrete condition
        model.setCondition("myCondition");
        String expected = "IfModel [condition=\"myCondition\"]";
        assertEquals("toString with non‑null condition", expected, model.toString());
    }

    /*** 3. Edge cases & exception handling ***/

    @Test
    public void testEqualsAndHashCode() {
        IfModel m1 = new IfModel();
        IfModel m2 = new IfModel();

        // both empty -> equal
        assertTrue("Two fresh models should be equal", m1.equals(m2));
        assertEquals("Hash codes should match for equal objects", m1.hashCode(), m2.hashCode());

        // same reference
        assertTrue("Object should be equal to itself", m1.equals(m1));

        // compare with null
        assertFalse("Model should not be equal to null", m1.equals(null));

        // compare with different class
        Model other = new Model();
        assertFalse("Model should not be equal to a different class", m1.equals(other));

        // change condition
        m1.setCondition("cond");
        assertFalse("Models with different condition should not be equal", m1.equals(m2));
        // make m2 match
        m2.setCondition("cond");
        assertTrue("Models become equal after matching condition", m1.equals(m2));
        assertEquals("Hash codes must stay consistent after matching condition", m1.hashCode(), m2.hashCode());

        // change branchState
        m1.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertFalse("Models with different branchState should not be equal", m1.equals(m2));
        m2.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertTrue("Models become equal after matching branchState", m1.equals(m2));
        assertEquals("Hash codes must stay consistent after matching branchState", m1.hashCode(), m2.hashCode());

        // set branchState to null on both
        m1.resetBranchState();
        m2.resetBranchState();
        assertTrue("Both with null branchState should still be equal", m1.equals(m2));
    }

    @Test
    public void testHashCodeConsistency() {
        IfModel model = new IfModel();
        int firstHash = model.hashCode();
        int secondHash = model.hashCode();
        assertEquals("hashCode should be consistent across invocations", firstHash, secondHash);

        model.setCondition("a");
        int afterChangeHash = model.hashCode();
        assertNotEquals("hashCode should change when significant fields change", firstHash, afterChangeHash);
    }

    @Test
    public void testBranchStateNullHandlingInSetters() {
        IfModel model = new IfModel();

        // setBranchState(null) via the enum setter should not throw
        model.setBranchState((IfModel.BranchState) null);
        assertNull("BranchState should be null after setting null via enum setter", model.getBranchState());

        // resetBranchState uses the same setter internally
        model.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        assertNotNull(model.getBranchState());
        model.resetBranchState();
        assertNull("resetBranchState should result in null branchState", model.getBranchState());
    }

    @Test
    public void testConditionWithSpecialCharacters() {
        IfModel model = new IfModel();
        String special = "cond\"with\\quotes\nand\ttabs";
        model.setCondition(special);
        assertEquals("Condition with special characters should be preserved", special, model.getCondition());

        // verify toString reflects the exact string (quotes are escaped by Java string literal)
        String expected = "IfModel [condition=\"" + special + "\"]";
        assertEquals("toString should include the exact condition string", expected, model.toString());
    }
}
