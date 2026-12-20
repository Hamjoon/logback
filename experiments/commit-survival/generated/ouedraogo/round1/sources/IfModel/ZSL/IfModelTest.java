package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IfModelTest {

    @Test
    public void testGettersAndSetters() {
        IfModel ifModel = new IfModel();

        // default values
        assertNull(ifModel.getCondition());
        assertNull(ifModel.getBranchState());

        // set and get condition
        String condition = "someCondition";
        ifModel.setCondition(condition);
        assertEquals(condition, ifModel.getCondition());

        // set and get branchState
        IfModel.BranchState state = IfModel.BranchState.IF_BRANCH;
        ifModel.setBranchState(state);
        assertEquals(state, ifModel.getBranchState());
    }

    @Test
    public void testSetBranchStateBooleanTrue() {
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(true);
        assertEquals(IfModel.BranchState.IF_BRANCH, ifModel.getBranchState());
    }

    @Test
    public void testSetBranchStateBooleanFalse() {
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(false);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, ifModel.getBranchState());
    }

    @Test
    public void testResetBranchState() {
        IfModel ifModel = new IfModel();
        ifModel.setBranchState(IfModel.BranchState.IN_ERROR);
        assertNotNull(ifModel.getBranchState());

        ifModel.resetBranchState();
        assertNull(ifModel.getBranchState());
    }

    @Test
    public void testToString() {
        IfModel ifModel = new IfModel();
        ifModel.setCondition("myCondition");
        String expected = "IfModel [condition=\"myCondition\"]";
        assertEquals(expected, ifModel.toString());
    }

    @Test
    public void testEqualsReflexive() {
        IfModel ifModel = new IfModel();
        ifModel.setCondition("c");
        ifModel.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertTrue(ifModel.equals(ifModel));
    }

    @Test
    public void testEqualsSymmetricAndConsistent() {
        IfModel a = new IfModel();
        a.setCondition("c");
        a.setBranchState(IfModel.BranchState.ELSE_BRANCH);

        IfModel b = new IfModel();
        b.setCondition("c");
        b.setBranchState(IfModel.BranchState.ELSE_BRANCH);

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsWithNullAndDifferentClass() {
        IfModel ifModel = new IfModel();
        assertFalse(ifModel.equals(null));
        assertFalse(ifModel.equals("a string"));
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
    public void testEqualsBothNullFields() {
        IfModel a = new IfModel(); // both fields null
        IfModel b = new IfModel(); // both fields null
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeChangesWithState() {
        IfModel model = new IfModel();
        int hash1 = model.hashCode();

        model.setCondition("cond");
        int hash2 = model.hashCode();
        assertNotEquals(hash1, hash2);

        model.setBranchState(IfModel.BranchState.IN_ERROR);
        int hash3 = model.hashCode();
        assertNotEquals(hash2, hash3);
    }

    @Test
    public void testMakeNewInstance() {
        IfModel original = new IfModel();
        original.setCondition("orig");
        original.setBranchState(IfModel.BranchState.IF_BRANCH);

        IfModel newInstance = original.makeNewInstance();
        assertNotSame(original, newInstance);
        assertNull(newInstance.getCondition());
        assertNull(newInstance.getBranchState());
    }

    @Test
    public void testMirrorViaDuplicate() {
        IfModel source = new IfModel();
        source.setCondition("sourceCond");
        source.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        source.setTag("someTag");
        source.setLineNumber(42);

        // Model.duplicate creates a new instance and mirrors the source
        Model duplicated = Model.duplicate(source);
        assertTrue(duplicated instanceof IfModel);
        IfModel copy = (IfModel) duplicated;

        // Verify that all relevant fields are copied
        assertEquals(source.getCondition(), copy.getCondition());
        assertEquals(source.getBranchState(), copy.getBranchState());
        assertEquals(source.getTag(), copy.getTag());
        assertEquals(source.getLineNumber(), copy.getLineNumber());

        // Ensure that changes to the original do not affect the copy
        source.setCondition("changed");
        source.setBranchState(IfModel.BranchState.IN_ERROR);
        assertNotEquals(source.getCondition(), copy.getCondition());
        assertNotEquals(source.getBranchState(), copy.getBranchState());
    }

    @Test
    public void testEqualsAndHashCodeWithSuperclassFields() {
        // Model has fields like tag and lineNumber; they participate in equals/hashCode via super
        IfModel a = new IfModel();
        a.setCondition("c");
        a.setBranchState(IfModel.BranchState.IF_BRANCH);
        a.setTag("tag1");
        a.setLineNumber(10);

        IfModel b = new IfModel();
        b.setCondition("c");
        b.setBranchState(IfModel.BranchState.IF_BRANCH);
        b.setTag("tag1");
        b.setLineNumber(10);

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // Change a superclass field
        a.setTag("differentTag");
        assertFalse(a.equals(b));
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testToStringContainsConditionEvenWhenNull() {
        IfModel model = new IfModel();
        model.setCondition(null);
        String result = model.toString();
        // Expected format: ClassName [condition="null"]
        assertThat(result, startsWith("IfModel [condition=\""));
        assertThat(result, endsWith("\"]"));
    }
}
