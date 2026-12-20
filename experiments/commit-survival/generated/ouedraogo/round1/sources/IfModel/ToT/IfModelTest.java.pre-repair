package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IfModelTest {

    /** Helper to create a fully populated IfModel */
    private IfModel createPopulatedIfModel() {
        IfModel model = new IfModel();
        model.setCondition("someCondition");
        model.setBranchState(IfModel.BranchState.IF_BRANCH);
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("body text");
        return model;
    }

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        IfModel original = new IfModel();
        original.setCondition("orig");
        original.setBranchState(IfModel.BranchState.ELSE_BRANCH);

        IfModel newInstance = original.makeNewInstance();

        assertNotSame("makeNewInstance should return a new object", original, newInstance);
        assertTrue("new instance must be of type IfModel", newInstance instanceof IfModel);
        // New instance should have default (null) fields
        assertNull(newInstance.getCondition());
        assertNull(newInstance.getBranchState());
    }

    @Test
    public void testMirrorCopiesAllRelevantState() {
        IfModel source = createPopulatedIfModel();
        IfModel target = new IfModel();

        // Populate target with different data to ensure overwrite
        target.setCondition("different");
        target.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        target.setTag("otherTag");
        target.setLineNumber(99);
        target.addText("other body");

        target.mirror(source);

        // Verify Model fields are mirrored (superclass behavior)
        assertEquals("tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("lineNumber should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("body text should be mirrored", source.getBodyText(), target.getBodyText());

        // Verify IfModel specific fields
        assertEquals("condition should be mirrored", source.getCondition(), target.getCondition());
        assertEquals("branchState should be mirrored", source.getBranchState(), target.getBranchState());
    }

    @Test
    public void testGettersAndSettersWork() {
        IfModel model = new IfModel();

        model.setCondition("cond");
        assertEquals("cond", model.getCondition());

        model.setBranchState(IfModel.BranchState.IN_ERROR);
        assertEquals(IfModel.BranchState.IN_ERROR, model.getBranchState());
    }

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
        assertNull("resetBranchState should set branchState to null", model.getBranchState());
    }

    @Test
    public void testToStringFormat() {
        IfModel model = new IfModel();
        model.setCondition("myCond");
        String expected = "IfModel [condition=\"myCond\"]";
        assertEquals(expected, model.toString());
    }

    @Test
    public void testEqualsAndHashCodeReflexiveSymmetric() {
        IfModel a = createPopulatedIfModel();
        IfModel b = createPopulatedIfModel();

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Consistent hashCode
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsDifferentCondition() {
        IfModel a = createPopulatedIfModel();
        IfModel b = createPopulatedIfModel();
        b.setCondition("differentCondition");

        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    @Test
    public void testEqualsDifferentBranchState() {
        IfModel a = createPopulatedIfModel();
        IfModel b = createPopulatedIfModel();
        b.setBranchState(IfModel.BranchState.ELSE_BRANCH);

        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    @Test
    public void testEqualsNullAndDifferentClass() {
        IfModel model = new IfModel();
        assertFalse(model.equals(null));
        assertFalse(model.equals("a string"));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        IfModel a = new IfModel();
        a.setCondition("cond");
        a.setBranchState(IfModel.BranchState.IF_BRANCH);

        IfModel b = new IfModel();
        b.setCondition("cond");
        b.setBranchState(IfModel.BranchState.IF_BRANCH);

        // Objects are equal -> hashCodes must be equal
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // Change a field -> hashCodes likely differ
        b.setCondition("other");
        assertFalse(a.equals(b));
        // Not required by contract, but usually hashCodes differ
        assertThat(b.hashCode(), not(equalTo(a.hashCode())));
    }

    @Test
    public void testModelSuperclassEqualityInfluence() {
        // Two IfModel objects with same IfModel fields but different Model tag should NOT be equal
        IfModel a = createPopulatedIfModel();
        IfModel b = createPopulatedIfModel();
        b.setTag("differentTag"); // changes superclass state

        // The equals implementation calls super.equals, which checks Model equality
        assertFalse("IfModel equality should consider superclass fields", a.equals(b));
    }

    @Test
    public void testDeepCopyViaModelDuplicate() {
        // Model.duplicate uses makeNewInstance and mirror internally.
        IfModel original = createPopulatedIfModel();
        Model duplicate = Model.duplicate(original);

        assertTrue("duplicate should be an instance of IfModel", duplicate instanceof IfModel);
        IfModel copy = (IfModel) duplicate;

        // Verify deep equality (all fields copied)
        assertEquals(original, copy);
        // Ensure they are distinct objects
        assertNotSame(original, copy);
    }
}
