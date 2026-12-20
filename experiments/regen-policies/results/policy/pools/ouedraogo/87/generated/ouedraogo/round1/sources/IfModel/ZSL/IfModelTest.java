package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IfModelTest {

    @Test
    public void testConditionGetterSetter() {
        IfModel model = new IfModel();
        assertNull(model.getCondition());

        String cond = "someCondition";
        model.setCondition(cond);
        assertEquals(cond, model.getCondition());

        // setting null again should be allowed
        model.setCondition(null);
        assertNull(model.getCondition());
    }

    @Test
    public void testBranchStateGetterSetter() {
        IfModel model = new IfModel();
        assertNull(model.getBranchState());

        model.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertEquals(IfModel.BranchState.IF_BRANCH, model.getBranchState());

        model.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, model.getBranchState());

        model.setBranchState(IfModel.BranchState.IN_ERROR);
        assertEquals(IfModel.BranchState.IN_ERROR, model.getBranchState());

        // reset to null
        model.resetBranchState();
        assertNull(model.getBranchState());
    }

    @Test
    public void testSetBranchStateBoolean() {
        IfModel model = new IfModel();

        model.setBranchState(true);
        assertEquals(IfModel.BranchState.IF_BRANCH, model.getBranchState());

        model.setBranchState(false);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, model.getBranchState());
    }

    @Test
    public void testResetBranchState() {
        IfModel model = new IfModel();
        model.setBranchState(IfModel.BranchState.IN_ERROR);
        assertNotNull(model.getBranchState());

        model.resetBranchState();
        assertNull(model.getBranchState());
    }

    @Test
    public void testToString() {
        IfModel model = new IfModel();
        model.setCondition("testCond");
        String expected = "IfModel [condition=\"testCond\"]";
        assertEquals(expected, model.toString());

        // when condition is null
        model.setCondition(null);
        expected = "IfModel [condition=\"null\"]";
        assertEquals(expected, model.toString());
    }

    @Test
    public void testEqualsAndHashCode() {
        IfModel m1 = new IfModel();
        IfModel m2 = new IfModel();

        // both empty -> equal
        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());

        // different condition
        m1.setCondition("cond");
        assertNotEquals(m1, m2);
        assertNotEquals(m1.hashCode(), m2.hashCode());

        m2.setCondition("cond");
        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());

        // different branch state
        m1.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertNotEquals(m1, m2);
        assertNotEquals(m1.hashCode(), m2.hashCode());

        m2.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertEquals(m1, m2);
        assertEquals(m1.hashCode(), m2.hashCode());

        // compare with different class
        Model other = new Model();
        assertNotEquals(m1, other);
    }

    @Test
    public void testMakeNewInstanceCreatesSeparateObject() {
        IfModel original = new IfModel();
        original.setCondition("orig");
        original.setBranchState(IfModel.BranchState.ELSE_BRANCH);

        IfModel copy = original.makeNewInstance();
        assertNotSame(original, copy);
        // new instance should have default (null) fields
        assertNull(copy.getCondition());
        assertNull(copy.getBranchState());
    }

    @Test
    public void testMirrorCopiesFields() {
        IfModel source = new IfModel();
        source.setCondition("sourceCond");
        source.setBranchState(IfModel.BranchState.IN_ERROR);
        source.setTag("sourceTag");
        source.setLineNumber(42);

        IfModel target = new IfModel();
        target.setCondition("old");
        target.setBranchState(IfModel.BranchState.IF_BRANCH);
        target.setTag("oldTag");
        target.setLineNumber(0);

        target.mirror(source);

        // fields defined in IfModel must be mirrored
        assertEquals(source.getCondition(), target.getCondition());
        assertEquals(source.getBranchState(), target.getBranchState());

        // a couple of inherited fields (tag, lineNumber) are also expected to be mirrored
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        IfModel original = new IfModel();
        original.setCondition("dupCond");
        original.setBranchState(IfModel.BranchState.IF_BRANCH);
        original.setTag("dupTag");
        original.setLineNumber(7);

        Model duplicated = Model.duplicate(original);
        assertNotSame(original, duplicated);
        assertTrue(duplicated instanceof IfModel);
        IfModel dupIf = (IfModel) duplicated;

        // All visible state should be equal
        assertEquals(original.getCondition(), dupIf.getCondition());
        assertEquals(original.getBranchState(), dupIf.getBranchState());
        assertEquals(original.getTag(), dupIf.getTag());
        assertEquals(original.getLineNumber(), dupIf.getLineNumber());

        // Equality defined in IfModel should consider them equal
        assertEquals(original, dupIf);
        assertEquals(original.hashCode(), dupIf.hashCode());
    }
}
