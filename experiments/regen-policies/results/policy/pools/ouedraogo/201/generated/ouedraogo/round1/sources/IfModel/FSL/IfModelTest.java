package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;

public class IfModelTest {

    @Test
    public void testConditionGetterSetter() {
        IfModel im = new IfModel();
        assertNull("Condition should be null initially", im.getCondition());

        im.setCondition("someCondition");
        assertEquals("someCondition", im.getCondition());

        im.setCondition(null);
        assertNull(im.getCondition());
    }

    @Test
    public void testBranchStateGetterSetter() {
        IfModel im = new IfModel();
        assertNull("BranchState should be null initially", im.getBranchState());

        im.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertEquals(IfModel.BranchState.IF_BRANCH, im.getBranchState());

        im.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, im.getBranchState());

        im.setBranchState(IfModel.BranchState.IN_ERROR);
        assertEquals(IfModel.BranchState.IN_ERROR, im.getBranchState());
    }

    @Test
    public void testSetBranchStateBooleanProxy() {
        IfModel im = new IfModel();

        im.setBranchState(true);
        assertEquals(IfModel.BranchState.IF_BRANCH, im.getBranchState());

        im.setBranchState(false);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, im.getBranchState());
    }

    @Test
    public void testResetBranchState() {
        IfModel im = new IfModel();
        im.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertNotNull(im.getBranchState());

        im.resetBranchState();
        assertNull("resetBranchState should set branchState to null", im.getBranchState());
    }

    @Test
    public void testToString() {
        IfModel im = new IfModel();
        im.setCondition("myCond");
        String expected = "IfModel [condition=\"myCond\"]";
        assertEquals(expected, im.toString());

        im.setCondition(null);
        expected = "IfModel [condition=\"null\"]";
        assertEquals(expected, im.toString());
    }

    @Test
    public void testMakeNewInstance() {
        IfModel im = new IfModel();
        im.setCondition("orig");
        im.setBranchState(IfModel.BranchState.IF_BRANCH);
        im.setTag("tag");
        im.setLineNumber(42);

        IfModel newInst = im.makeNewInstance();
        assertNotSame(im, newInst);
        assertNull("New instance should have null condition", newInst.getCondition());
        assertNull("New instance should have null branchState", newInst.getBranchState());
        // Model fields are not automatically copied by makeNewInstance
        assertNull("Tag should be null on fresh instance", newInst.getTag());
        assertEquals(0, newInst.getLineNumber());
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        IfModel source = new IfModel();
        source.setCondition("sourceCond");
        source.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        source.setTag("sourceTag");
        source.setLineNumber(123);

        IfModel target = new IfModel();
        target.setCondition("targetCond");
        target.setBranchState(IfModel.BranchState.IF_BRANCH);
        target.setTag("targetTag");
        target.setLineNumber(0);

        // Perform mirroring
        target.mirror(source);

        // Verify that both Model fields and IfModel fields are mirrored
        assertEquals("sourceCond", target.getCondition());
        assertEquals(IfModel.BranchState.ELSE_BRANCH, target.getBranchState());
        assertEquals("sourceTag", target.getTag());
        assertEquals(123, target.getLineNumber());
    }

    @Test
    public void testEqualsAndHashCodeReflexiveSymmetricTransitive() {
        IfModel a = new IfModel();
        a.setCondition("c");
        a.setBranchState(IfModel.BranchState.IF_BRANCH);
        a.setTag("t");
        a.setLineNumber(1);

        IfModel b = new IfModel();
        b.setCondition("c");
        b.setBranchState(IfModel.BranchState.IF_BRANCH);
        b.setTag("t");
        b.setLineNumber(1);

        IfModel c = new IfModel();
        c.setCondition("c");
        c.setBranchState(IfModel.BranchState.IF_BRANCH);
        c.setTag("t");
        c.setLineNumber(1);

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Transitive
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // Consistent hashCode for equal objects
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(b.hashCode(), c.hashCode());
    }

    @Test
    public void testEqualsWithDifferentStateOrCondition() {
        IfModel base = new IfModel();
        base.setCondition("cond");
        base.setBranchState(IfModel.BranchState.IF_BRANCH);

        IfModel diffCond = new IfModel();
        diffCond.setCondition("other");
        diffCond.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertFalse(base.equals(diffCond));

        IfModel diffBranch = new IfModel();
        diffBranch.setCondition("cond");
        diffBranch.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        assertFalse(base.equals(diffBranch));

        IfModel nullBranch = new IfModel();
        nullBranch.setCondition("cond");
        nullBranch.setBranchState(null);
        assertFalse(base.equals(nullBranch));
    }

    @Test
    public void testEqualsWithNullAndDifferentClass() {
        IfModel im = new IfModel();
        assertFalse(im.equals(null));

        // Different class
        Model other = new Model() {
            @Override
            protected Model makeNewInstance() {
                return null;
            }

            @Override
            protected void mirror(Model that) {
            }
        };
        assertFalse(im.equals(other));
    }

    @Test
    public void testHashCodeChangesWhenFieldsChange() {
        IfModel im = new IfModel();
        int hash1 = im.hashCode();

        im.setCondition("x");
        int hash2 = im.hashCode();
        assertNotEquals(hash1, hash2);

        im.setBranchState(IfModel.BranchState.IF_BRANCH);
        int hash3 = im.hashCode();
        assertNotEquals(hash2, hash3);
    }
}
