package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class IfModelTest {

    /* -----------------------------------------------------------------------
     *  Basic getters / setters
     * ----------------------------------------------------------------------- */
    @Test
    public void testConditionGetterSetter() {
        IfModel model = new IfModel();
        assertNull("initial condition should be null", model.getCondition());

        String cond = "someCondition == true";
        model.setCondition(cond);
        assertEquals("getter should return the value set by setter", cond, model.getCondition());
    }

    @Test
    public void testBranchStateGetterSetter() {
        IfModel model = new IfModel();
        assertNull("initial branchState should be null", model.getBranchState());

        model.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertEquals(IfModel.BranchState.IF_BRANCH, model.getBranchState());

        model.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, model.getBranchState());

        model.setBranchState(IfModel.BranchState.IN_ERROR);
        assertEquals(IfModel.BranchState.IN_ERROR, model.getBranchState());
    }

    /* -----------------------------------------------------------------------
     *  Boolean convenience setter and reset
     * ----------------------------------------------------------------------- */
    @Test
    public void testSetBranchStateBooleanTrue() {
        IfModel model = new IfModel();
        model.setBranchState(true);
        assertEquals(IfModel.BranchState.IF_BRANCH, model.getBranchState());
    }

    @Test
    public void testSetBranchStateBooleanFalse() {
        IfModel model = new IfModel();
        model.setBranchState(false);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, model.getBranchState());
    }

    @Test
    public void testResetBranchState() {
        IfModel model = new IfModel();
        model.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertNotNull(model.getBranchState());

        model.resetBranchState();
        assertNull("resetBranchState should set the branchState to null", model.getBranchState());
    }

    /* -----------------------------------------------------------------------
     *  toString representation
     * ----------------------------------------------------------------------- */
    @Test
    public void testToStringWithCondition() {
        IfModel model = new IfModel();
        model.setCondition("myCondition");
        String result = model.toString();

        // Expected format: ClassSimpleName [condition="value"]
        assertThat(result, startsWith("IfModel [condition=\""));
        assertThat(result, endsWith("\"]"));
        assertThat(result, containsString("myCondition"));
    }

    @Test
    public void testToStringWithoutCondition() {
        IfModel model = new IfModel(); // condition is null
        String result = model.toString();
        assertEquals("IfModel [condition=\"null\"]", result);
    }

    /* -----------------------------------------------------------------------
     *  makeNewInstance – should create a fresh instance
     * ----------------------------------------------------------------------- */
    @Test
    public void testMakeNewInstanceCreatesNewObject() {
        IfModel original = new IfModel();
        original.setCondition("cond");
        original.setBranchState(IfModel.BranchState.IF_BRANCH);

        IfModel copy = original.makeNewInstance();
        assertNotSame("makeNewInstance must return a new instance", original, copy);
        // New instance should have default (null) fields
        assertNull(copy.getCondition());
        assertNull(copy.getBranchState());
    }

    /* -----------------------------------------------------------------------
     *  mirror – copies all fields from another IfModel
     * ----------------------------------------------------------------------- */
    @Test
    public void testMirrorCopiesState() {
        IfModel source = new IfModel();
        source.setCondition("sourceCond");
        source.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        source.setTag("sourceTag");
        source.setLineNumber(42);

        IfModel target = new IfModel();
        target.setCondition("targetCond");
        target.setBranchState(IfModel.BranchState.IF_BRANCH);
        target.setTag("targetTag");
        target.setLineNumber(1);

        // Perform mirror
        target.mirror(source);

        // Verify that all Model fields and IfModel fields are copied
        assertEquals("condition should be copied", source.getCondition(), target.getCondition());
        assertEquals("branchState should be copied", source.getBranchState(), target.getBranchState());
        assertEquals("tag should be copied via Model.mirror", source.getTag(), target.getTag());
        assertEquals("lineNumber should be copied via Model.mirror", source.getLineNumber(), target.getLineNumber());
    }

    /* -----------------------------------------------------------------------
     *  equals() contract
     * ----------------------------------------------------------------------- */
    @Test
    public void testEqualsReflexive() {
        IfModel model = new IfModel();
        model.setCondition("c");
        model.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertTrue(model.equals(model));
    }

    @Test
    public void testEqualsSymmetricAndTransitive() {
        IfModel a = new IfModel();
        a.setCondition("c");
        a.setBranchState(IfModel.BranchState.IF_BRANCH);

        IfModel b = new IfModel();
        b.setCondition("c");
        b.setBranchState(IfModel.BranchState.IF_BRANCH);

        IfModel c = new IfModel();
        c.setCondition("c");
        c.setBranchState(IfModel.BranchState.IF_BRANCH);

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        assertTrue(a.equals(c));
        assertTrue(b.equals(c));
        assertTrue(c.equals(a));
    }

    @Test
    public void testEqualsDifferentCondition() {
        IfModel a = new IfModel();
        a.setCondition("c1");
        a.setBranchState(IfModel.BranchState.IF_BRANCH);

        IfModel b = new IfModel();
        b.setCondition("c2");
        b.setBranchState(IfModel.BranchState.IF_BRANCH);

        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsDifferentBranchState() {
        IfModel a = new IfModel();
        a.setCondition("c");
        a.setBranchState(IfModel.BranchState.IF_BRANCH);

        IfModel b = new IfModel();
        b.setCondition("c");
        b.setBranchState(IfModel.BranchState.ELSE_BRANCH);

        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsWithNullAndOtherClass() {
        IfModel model = new IfModel();
        assertFalse(model.equals(null));
        assertFalse(model.equals("some string"));
    }

    @Test
    public void testEqualsWhenBothFieldsNull() {
        IfModel a = new IfModel(); // condition=null, branchState=null
        IfModel b = new IfModel();
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    /* -----------------------------------------------------------------------
     *  hashCode consistency with equals
     * ----------------------------------------------------------------------- */
    @Test
    public void testHashCodeConsistency() {
        IfModel a = new IfModel();
        a.setCondition("cond");
        a.setBranchState(IfModel.BranchState.IF_BRANCH);

        IfModel b = new IfModel();
        b.setCondition("cond");
        b.setBranchState(IfModel.BranchState.IF_BRANCH);

        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDifferentWhenStateDiffers() {
        IfModel a = new IfModel();
        a.setCondition("cond");
        a.setBranchState(IfModel.BranchState.IF_BRANCH);

        IfModel b = new IfModel();
        b.setCondition("cond");
        b.setBranchState(IfModel.BranchState.ELSE_BRANCH);

        // Not guaranteed by contract, but highly likely; we assert inequality to catch obvious bugs
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /* -----------------------------------------------------------------------
     *  Integration test: duplicate via Model.duplicate (uses mirror internally)
     * ----------------------------------------------------------------------- */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        IfModel original = new IfModel();
        original.setCondition("dupCond");
        original.setBranchState(IfModel.BranchState.IN_ERROR);
        original.setTag("dupTag");
        original.setLineNumber(99);

        Model duplicate = Model.duplicate(original);
        assertTrue("duplicate should be equal to original", original.equals(duplicate));
        assertNotSame("duplicate must be a different instance", original, duplicate);
    }
}
