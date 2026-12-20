package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class IfModelTest {

    /* --------------------------------------------------------------
     *  Basic getters / setters and boolean convenience method
     * ------------------------------------------------------------ */
    @Test
    public void testConditionGetterSetter() {
        IfModel im = new IfModel();
        assertNull(im.getCondition());

        im.setCondition("someCondition");
        assertEquals("someCondition", im.getCondition());

        im.setCondition(null);
        assertNull(im.getCondition());
    }

    @Test
    public void testBranchStateGetterSetter() {
        IfModel im = new IfModel();
        assertNull(im.getBranchState());

        im.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertEquals(IfModel.BranchState.IF_BRANCH, im.getBranchState());

        im.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, im.getBranchState());

        im.setBranchState(null);
        assertNull(im.getBranchState());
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
        im.setBranchState(IfModel.BranchState.IN_ERROR);
        assertEquals(IfModel.BranchState.IN_ERROR, im.getBranchState());

        im.resetBranchState();
        assertNull(im.getBranchState());
    }

    /* --------------------------------------------------------------
     *  toString()
     * ------------------------------------------------------------ */
    @Test
    public void testToStringFormatting() {
        IfModel im = new IfModel();
        im.setCondition("myCond");
        String s = im.toString();
        assertThat(s, startsWith("IfModel [condition=\""));
        assertThat(s, containsString("myCond"));
        assertThat(s, endsWith("\"]"));
    }

    /* --------------------------------------------------------------
     *  makeNewInstance()
     * ------------------------------------------------------------ */
    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        IfModel original = new IfModel();
        original.setCondition("cond");
        original.setBranchState(IfModel.BranchState.IF_BRANCH);
        original.setTag("myTag");
        original.setLineNumber(42);

        IfModel fresh = original.makeNewInstance();
        // fresh must be a distinct object
        assertNotSame(original, fresh);
        // default values
        assertNull(fresh.getCondition());
        assertNull(fresh.getBranchState());
        // super fields are also default (we cannot guarantee values, just that they are not the same as original)
        assertNotEquals(original.getTag(), fresh.getTag());
        assertNotEquals(original.getLineNumber(), fresh.getLineNumber());
    }

    /* --------------------------------------------------------------
     *  mirror()
     * ------------------------------------------------------------ */
    @Test
    public void testMirrorCopiesAllRelevantState() {
        IfModel source = new IfModel();
        source.setCondition("sourceCond");
        source.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        source.setTag("sourceTag");
        source.setLineNumber(100);

        IfModel target = new IfModel();
        // give target different initial state to ensure copying occurs
        target.setCondition("targetCond");
        target.setBranchState(IfModel.BranchState.IF_BRANCH);
        target.setTag("targetTag");
        target.setLineNumber(1);

        target.mirror(source);

        // own fields
        assertEquals("sourceCond", target.getCondition());
        assertEquals(IfModel.BranchState.ELSE_BRANCH, target.getBranchState());

        // super fields (Model)
        assertEquals("sourceTag", target.getTag());
        assertEquals(100, target.getLineNumber());
    }

    /* --------------------------------------------------------------
     *  equals() and hashCode()
     * ------------------------------------------------------------ */
    @Test
    public void testEqualsReflexiveAndNullAndDifferentClass() {
        IfModel im = new IfModel();
        assertTrue(im.equals(im));          // reflexive
        assertFalse(im.equals(null));       // null
        assertFalse(im.equals("someString")); // different class
    }

    @Test
    public void testEqualsAndHashCodeWithSameContent() {
        IfModel a = new IfModel();
        a.setCondition("cond");
        a.setBranchState(IfModel.BranchState.IN_ERROR);
        a.setTag("tag");
        a.setLineNumber(7);

        IfModel b = new IfModel();
        b.setCondition("cond");
        b.setBranchState(IfModel.BranchState.IN_ERROR);
        b.setTag("tag");
        b.setLineNumber(7);

        // they should be equal
        assertEquals(a, b);
        assertEquals(b, a);
        // and have identical hash codes
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsDetectsDifferencesInCondition() {
        IfModel a = new IfModel();
        a.setCondition("condA");
        a.setBranchState(IfModel.BranchState.IF_BRANCH);

        IfModel b = new IfModel();
        b.setCondition("condB");
        b.setBranchState(IfModel.BranchState.IF_BRANCH);

        assertNotEquals(a, b);
    }

    @Test
    public void testEqualsDetectsDifferencesInBranchState() {
        IfModel a = new IfModel();
        a.setCondition("cond");
        a.setBranchState(IfModel.BranchState.IF_BRANCH);

        IfModel b = new IfModel();
        b.setCondition("cond");
        b.setBranchState(IfModel.BranchState.ELSE_BRANCH);

        assertNotEquals(a, b);
    }

    @Test
    public void testEqualsConsidersSuperClassFields() {
        IfModel a = new IfModel();
        a.setCondition("c");
        a.setBranchState(IfModel.BranchState.IF_BRANCH);
        a.setTag("tag1");
        a.setLineNumber(10);

        IfModel b = new IfModel();
        b.setCondition("c");
        b.setBranchState(IfModel.BranchState.IF_BRANCH);
        b.setTag("tag2"); // different tag
        b.setLineNumber(10);

        // because Model's equals includes the tag, they must NOT be equal
        assertNotEquals(a, b);
    }

    @Test
    public void testHashCodeChangesWhenStateChanges() {
        IfModel im = new IfModel();
        int originalHash = im.hashCode();

        im.setCondition("newCond");
        assertNotEquals(originalHash, im.hashCode());

        int afterCondHash = im.hashCode();
        im.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertNotEquals(afterCondHash, im.hashCode());
    }

    /* --------------------------------------------------------------
     *  Integration: duplicate() from Model should produce an equal copy
     * ------------------------------------------------------------ */
    @Test
    public void testDuplicateCreatesEqualIfModel() {
        IfModel original = new IfModel();
        original.setCondition("dupCond");
        original.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        original.setTag("dupTag");
        original.setLineNumber(55);

        Model duplicated = Model.duplicate(original);
        // duplicated is declared as Model, cast back to IfModel for deeper checks
        assertTrue(duplicated instanceof IfModel);
        IfModel copy = (IfModel) duplicated;

        assertEquals(original, copy);
        assertEquals(original.hashCode(), copy.hashCode());
    }
}
