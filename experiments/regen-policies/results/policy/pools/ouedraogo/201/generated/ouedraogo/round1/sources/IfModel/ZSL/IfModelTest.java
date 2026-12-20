package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class IfModelTest {

    /** Helper to create a fresh IfModel with optional fields set */
    private IfModel createIfModel(String condition, IfModel.BranchState state, String tag) {
        IfModel im = new IfModel();
        im.setCondition(condition);
        im.setBranchState(state);
        if (tag != null) {
            im.setTag(tag);
        }
        return im;
    }

    @Test
    public void testGetSetCondition() {
        IfModel im = new IfModel();
        assertNull("Condition should be null initially", im.getCondition());

        String cond = "someCondition == true";
        im.setCondition(cond);
        assertEquals("Getter should return the value set by setter", cond, im.getCondition());

        // change to another value
        String other = "otherCondition";
        im.setCondition(other);
        assertEquals(other, im.getCondition());
    }

    @Test
    public void testGetSetBranchState() {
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
    public void testSetBranchStateBoolean() {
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
        assertNull("resetBranchState should nullify the branchState", im.getBranchState());
    }

    @Test
    public void testToStringFormatting() {
        IfModel im = new IfModel();
        im.setCondition("x > 5");
        String expected = "IfModel [condition=\"x > 5\"]";
        assertEquals(expected, im.toString());

        // null condition case
        im.setCondition(null);
        expected = "IfModel [condition=\"null\"]";
        assertEquals(expected, im.toString());
    }

    @Test
    public void testMakeNewInstance() {
        IfModel im = new IfModel();
        im.setCondition("cond");
        im.setBranchState(IfModel.BranchState.IF_BRANCH);
        im.setTag("myTag");

        IfModel newInst = im.makeNewInstance();
        assertNotSame("makeNewInstance should return a different object", im, newInst);
        assertTrue("Returned instance should be of type IfModel", newInst instanceof IfModel);
        // default fields must be null / default
        assertNull(newInst.getCondition());
        assertNull(newInst.getBranchState());
        assertNull(newInst.getTag());
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        IfModel source = new IfModel();
        source.setCondition("srcCond");
        source.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        source.setTag("srcTag");
        source.setLineNumber(42);

        IfModel target = new IfModel();
        // pre‑populate target with different values to ensure they are overwritten
        target.setCondition("oldCond");
        target.setBranchState(IfModel.BranchState.IF_BRANCH);
        target.setTag("oldTag");
        target.setLineNumber(0);

        // perform mirror
        target.mirror(source);

        // verify super fields copied
        assertEquals("Tag should be mirrored", "srcTag", target.getTag());
        assertEquals("Line number should be mirrored", 42, target.getLineNumber());

        // verify IfModel specific fields copied
        assertEquals("Condition should be mirrored", "srcCond", target.getCondition());
        assertEquals("BranchState should be mirrored", IfModel.BranchState.ELSE_BRANCH, target.getBranchState());
    }

    @Test
    public void testEqualsAndHashCode() {
        IfModel im1 = createIfModel("c1", IfModel.BranchState.IF_BRANCH, "tag1");
        IfModel im2 = createIfModel("c1", IfModel.BranchState.IF_BRANCH, "tag1");

        // reflexive
        assertTrue(im1.equals(im1));

        // symmetric & transitive via equals contract
        assertTrue(im1.equals(im2));
        assertTrue(im2.equals(im1));
        assertEquals(im1.hashCode(), im2.hashCode());

        // different condition
        IfModel imDiffCond = createIfModel("different", IfModel.BranchState.IF_BRANCH, "tag1");
        assertFalse(im1.equals(imDiffCond));

        // different branchState
        IfModel imDiffState = createIfModel("c1", IfModel.BranchState.ELSE_BRANCH, "tag1");
        assertFalse(im1.equals(imDiffState));

        // different super field (tag)
        IfModel imDiffTag = createIfModel("c1", IfModel.BranchState.IF_BRANCH, "differentTag");
        assertFalse(im1.equals(imDiffTag));

        // compare with null and other class
        assertFalse(im1.equals(null));
        assertFalse(im1.equals("someString"));
    }

    @Test
    public void testEqualsWithNullFields() {
        // both condition and branchState null, same super state
        IfModel a = new IfModel();
        IfModel b = new IfModel();
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // one has condition set, other does not
        a.setCondition("cond");
        assertFalse(a.equals(b));
        b.setCondition("cond");
        assertTrue(a.equals(b));

        // one has branchState set, other does not
        a.setBranchState(IfModel.BranchState.IN_ERROR);
        assertFalse(a.equals(b));
        b.setBranchState(IfModel.BranchState.IN_ERROR);
        assertTrue(a.equals(b));
    }
}
