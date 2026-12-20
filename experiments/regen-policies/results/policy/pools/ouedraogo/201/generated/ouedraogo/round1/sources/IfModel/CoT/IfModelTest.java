package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IfModelTest {

    /**
     * List of public methods in {@link IfModel} (including inherited signatures that are
     * overridden):
     *
     * <pre>
     * String getCondition()
     * void setCondition(String condition)
     * BranchState getBranchState()
     * void setBranchState(BranchState state)
     * void setBranchState(boolean booleanProxy)
     * void resetBranchState()
     * String toString()
     * int hashCode()
     * boolean equals(Object obj)
     * </pre>
     *
     * All tests below exercise these methods.
     */

    /** Helper to create a fresh IfModel instance with default values. */
    private IfModel createDefault() {
        return new IfModel();
    }

    /* -------------------------------------------------------------
     *  Basic functionality tests
     * ------------------------------------------------------------- */

    @Test
    public void testConditionGetterSetter() {
        IfModel model = createDefault();
        assertNull("Condition should be null initially", model.getCondition());

        String cond = "level == INFO";
        model.setCondition(cond);
        assertEquals("Getter should return the value set by setter", cond, model.getCondition());

        // Change to another value, including empty string
        model.setCondition("");
        assertEquals("Empty string should be stored correctly", "", model.getCondition());

        // Null again
        model.setCondition(null);
        assertNull("Condition can be set back to null", model.getCondition());
    }

    @Test
    public void testBranchStateGetterSetter() {
        IfModel model = createDefault();
        assertNull("BranchState should be null initially", model.getBranchState());

        model.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertEquals(IfModel.BranchState.IF_BRANCH, model.getBranchState());

        model.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, model.getBranchState());

        model.setBranchState(IfModel.BranchState.IN_ERROR);
        assertEquals(IfModel.BranchState.IN_ERROR, model.getBranchState());

        // Reset to null via explicit null
        model.setBranchState((IfModel.BranchState) null);
        assertNull("BranchState can be set to null explicitly", model.getBranchState());
    }

    @Test
    public void testSetBranchStateBooleanProxy() {
        IfModel model = createDefault();

        model.setBranchState(true);
        assertEquals("true proxy should map to IF_BRANCH", IfModel.BranchState.IF_BRANCH, model.getBranchState());

        model.setBranchState(false);
        assertEquals("false proxy should map to ELSE_BRANCH", IfModel.BranchState.ELSE_BRANCH, model.getBranchState());
    }

    @Test
    public void testResetBranchState() {
        IfModel model = createDefault();
        model.setBranchState(IfModel.BranchState.IN_ERROR);
        assertNotNull("Pre‑condition: branchState not null", model.getBranchState());

        model.resetBranchState();
        assertNull("resetBranchState should set branchState to null", model.getBranchState());
    }

    @Test
    public void testToStringRepresentation() {
        IfModel model = createDefault();
        model.setCondition("foo == bar");
        String expected = "IfModel [condition=\"foo == bar\"]";
        assertEquals("toString should contain class name and condition", expected, model.toString());

        model.setCondition(null);
        expected = "IfModel [condition=\"null\"]";
        assertEquals("toString should handle null condition", expected, model.toString());
    }

    /* -------------------------------------------------------------
     *  Equality and hashCode tests – covering normal, edge and
     *  contract scenarios.
     * ------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCode_SameObject() {
        IfModel model = createDefault();
        assertTrue("Object must be equal to itself", model.equals(model));
        assertEquals("hashCode must be consistent with equals for same object", model.hashCode(), model.hashCode());
    }

    @Test
    public void testEqualsAndHashCode_EqualObjects() {
        IfModel m1 = createDefault();
        IfModel m2 = createDefault();

        // same condition & branchState (both null)
        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());

        // set same non‑null values
        m1.setCondition("x > 0");
        m2.setCondition("x > 0");
        m1.setBranchState(IfModel.BranchState.IF_BRANCH);
        m2.setBranchState(IfModel.BranchState.IF_BRANCH);

        assertEquals("Objects with same fields must be equal", m1, m2);
        assertEquals("Hash codes must match for equal objects", m1.hashCode(), m2.hashCode());
    }

    @Test
    public void testEquals_DifferentCondition() {
        IfModel m1 = createDefault();
        IfModel m2 = createDefault();

        m1.setCondition("a");
        m2.setCondition("b");

        assertNotEquals("Different condition values should make objects unequal", m1, m2);
    }

    @Test
    public void testEquals_DifferentBranchState() {
        IfModel m1 = createDefault();
        IfModel m2 = createDefault();

        m1.setBranchState(IfModel.BranchState.IF_BRANCH);
        m2.setBranchState(IfModel.BranchState.ELSE_BRANCH);

        assertNotEquals("Different branchState values should make objects unequal", m1, m2);
    }

    @Test
    public void testEquals_NullAndOtherClass() {
        IfModel model = createDefault();

        assertFalse("model should not be equal to null", model.equals(null));
        assertFalse("model should not be equal to an unrelated type", model.equals("some string"));
    }

    @Test
    public void testEquals_OneNullCondition() {
        IfModel m1 = createDefault();
        IfModel m2 = createDefault();

        m1.setCondition(null);
        m2.setCondition("not null");

        assertNotEquals("One null condition and one non‑null should be unequal", m1, m2);
    }

    @Test
    public void testHashCode_ConsistencyWithSuper() {
        // Model defines its own hashCode; ensure that IfModel adds its fields.
        IfModel model = createDefault();
        int hashWithoutFields = superHashCode(model); // helper defined below
        int hashWithFields = model.hashCode();

        // Changing a field must change the hash code
        model.setCondition("cond");
        assertNotEquals("Hash should change after modifying condition", hashWithFields, model.hashCode());

        // Reset and change branchState
        model = createDefault();
        int baseHash = model.hashCode();
        model.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertNotEquals("Hash should change after modifying branchState", baseHash, model.hashCode());
    }

    // -----------------------------------------------------------------
    // Helper to invoke Model's hashCode() (the superclass implementation)
    // -----------------------------------------------------------------
    private int superHashCode(IfModel model) {
        // Since Model.hashCode() is public, we can just call it via super reference
        // by casting to Model. This gives us the hash computed before IfModel adds its fields.
        return ((Model) model).hashCode();
    }
}
