package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IfModelTest {

    /* -------------------------------------------------------------
     *  Basic getters / setters
     * ------------------------------------------------------------- */

    @Test
    public void testConditionGetterSetter() {
        IfModel model = new IfModel();
        assertNull("Initial condition should be null", model.getCondition());

        String cond = "someCondition == true";
        model.setCondition(cond);
        assertEquals("Getter should return the value set by setter", cond, model.getCondition());

        // change to another value, including empty string
        model.setCondition("");
        assertEquals("Empty string should be stored correctly", "", model.getCondition());

        // set to null again
        model.setCondition(null);
        assertNull("Condition can be reset to null", model.getCondition());
    }

    @Test
    public void testBranchStateGetterSetter() {
        IfModel model = new IfModel();
        assertNull("Initial branchState should be null", model.getBranchState());

        model.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertEquals(IfModel.BranchState.IF_BRANCH, model.getBranchState());

        model.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, model.getBranchState());

        model.setBranchState(IfModel.BranchState.IN_ERROR);
        assertEquals(IfModel.BranchState.IN_ERROR, model.getBranchState());

        // reset to null
        model.resetBranchState();
        assertNull("resetBranchState should set branchState to null", model.getBranchState());
    }

    @Test
    public void testSetBranchStateBoolean() {
        IfModel model = new IfModel();

        model.setBranchState(true);
        assertEquals("true proxy should map to IF_BRANCH", IfModel.BranchState.IF_BRANCH, model.getBranchState());

        model.setBranchState(false);
        assertEquals("false proxy should map to ELSE_BRANCH", IfModel.BranchState.ELSE_BRANCH, model.getBranchState());
    }

    /* -------------------------------------------------------------
     *  toString representation
     * ------------------------------------------------------------- */

    @Test
    public void testToStringWithNullCondition() {
        IfModel model = new IfModel();
        String expected = "IfModel [condition=\"null\"]";
        assertEquals(expected, model.toString());
    }

    @Test
    public void testToStringWithNonNullCondition() {
        IfModel model = new IfModel();
        model.setCondition("myCondition");
        String expected = "IfModel [condition=\"myCondition\"]";
        assertEquals(expected, model.toString());
    }

    /* -------------------------------------------------------------
     *  Equality and hashCode
     * ------------------------------------------------------------- */

    @Test
    public void testEqualsReflexive() {
        IfModel model = new IfModel();
        assertTrue("Object must be equal to itself", model.equals(model));
    }

    @Test
    public void testEqualsSymmetricAndTransitive() {
        IfModel a = new IfModel();
        IfModel b = new IfModel();
        IfModel c = new IfModel();

        a.setCondition("cond");
        a.setBranchState(IfModel.BranchState.IF_BRANCH);

        b.setCondition("cond");
        b.setBranchState(IfModel.BranchState.IF_BRANCH);

        c.setCondition("cond");
        c.setBranchState(IfModel.BranchState.IF_BRANCH);

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsWithDifferentCondition() {
        IfModel a = new IfModel();
        IfModel b = new IfModel();

        a.setCondition("cond1");
        b.setCondition("cond2");

        a.setBranchState(IfModel.BranchState.IF_BRANCH);
        b.setBranchState(IfModel.BranchState.IF_BRANCH);

        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsWithDifferentBranchState() {
        IfModel a = new IfModel();
        IfModel b = new IfModel();

        a.setCondition("sameCond");
        b.setCondition("sameCond");

        a.setBranchState(IfModel.BranchState.IF_BRANCH);
        b.setBranchState(IfModel.BranchState.ELSE_BRANCH);

        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsWithNulls() {
        IfModel a = new IfModel();
        IfModel b = new IfModel();

        // both fields null
        assertTrue(a.equals(b));

        // one condition null, other non‑null
        a.setCondition("c");
        assertFalse(a.equals(b));
        b.setCondition("c");
        assertTrue(a.equals(b));

        // one branchState null, other non‑null
        a.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertFalse(a.equals(b));
        b.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertTrue(a.equals(b));
    }

    @Test
    public void testEqualsAgainstDifferentClassOrNull() {
        IfModel model = new IfModel();
        assertFalse(model.equals(null));
        assertFalse(model.equals("someString"));
    }

    @Test
    public void testHashCodeConsistency() {
        IfModel a = new IfModel();
        IfModel b = new IfModel();

        a.setCondition("hashCond");
        a.setBranchState(IfModel.BranchState.ELSE_BRANCH);

        b.setCondition("hashCond");
        b.setBranchState(IfModel.BranchState.ELSE_BRANCH);

        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeChangesWhenStateChanges() {
        IfModel model = new IfModel();
        int hash1 = model.hashCode();

        model.setCondition("newCond");
        int hash2 = model.hashCode();

        assertNotEquals("Changing condition should affect hashCode", hash1, hash2);

        model.setBranchState(IfModel.BranchState.IF_BRANCH);
        int hash3 = model.hashCode();

        assertNotEquals("Changing branchState should affect hashCode", hash2, hash3);
    }

    /* -------------------------------------------------------------
     *  makeNewInstance and mirror (deep copy) behaviour
     * ------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        IfModel original = new IfModel();
        original.setCondition("orig");
        original.setBranchState(IfModel.BranchState.IN_ERROR);

        IfModel copy = original.makeNewInstance();
        assertNotSame("makeNewInstance must return a new instance", original, copy);
        assertTrue("New instance should be of type IfModel", copy instanceof IfModel);
        // new instance has default (null) fields
        assertNull(copy.getCondition());
        assertNull(copy.getBranchState());
    }

    @Test
    public void testMirrorCopiesAllRelevantFields() {
        // Prepare source model with a variety of fields
        IfModel source = new IfModel();
        source.setCondition("mirroredCond");
        source.setBranchState(IfModel.BranchState.IF_BRANCH);
        source.setTag("sourceTag");
        source.setLineNumber(42);
        source.addText("some body text");

        // add a sub‑model to verify collection copying
        Model sub = new Model(); // Model is concrete, can be instantiated
        sub.setTag("subTag");
        source.addSubModel(sub);

        // Destination model initially different
        IfModel dest = new IfModel();
        dest.setCondition("different");
        dest.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        dest.setTag("destTag");
        dest.setLineNumber(99);
        dest.addText("different text");

        // Perform mirroring
        dest.mirror(source);

        // Verify primitive fields
        assertEquals("Condition must be mirrored", source.getCondition(), dest.getCondition());
        assertEquals("BranchState must be mirrored", source.getBranchState(), dest.getBranchState());
        assertEquals("Tag must be mirrored", source.getTag(), dest.getTag());
        assertEquals("LineNumber must be mirrored", source.getLineNumber(), dest.getLineNumber());
        assertEquals("Body text must be mirrored", source.getBodyText(), dest.getBodyText());

        // Verify sub‑model list is deep‑copied (same size and same elements)
        List<Model> sourceSubs = source.getSubModels();
        List<Model> destSubs = dest.getSubModels();
        assertEquals("Sub‑model list size must match", sourceSubs.size(), destSubs.size());

        // Since Model does not override equals, we compare tags
        assertThat(destSubs, hasSize(sourceSubs.size()));
        for (int i = 0; i < sourceSubs.size(); i++) {
            assertEquals(sourceSubs.get(i).getTag(), destSubs.get(i).getTag());
        }
    }

    @Test
    public void testDuplicateUsesMirror() {
        // Using Model.duplicate to create a copy
        IfModel original = new IfModel();
        original.setCondition("dupCond");
        original.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        original.setTag("dupTag");
        original.setLineNumber(7);
        original.addText("dup text");

        Model copy = Model.duplicate(original);
        assertTrue(copy instanceof IfModel);
        IfModel copyIf = (IfModel) copy;

        // All fields must be equal
        assertEquals(original.getCondition(), copyIf.getCondition());
        assertEquals(original.getBranchState(), copyIf.getBranchState());
        assertEquals(original.getTag(), copyIf.getTag());
        assertEquals(original.getLineNumber(), copyIf.getLineNumber());
        assertEquals(original.getBodyText(), copyIf.getBodyText());
    }

    /* -------------------------------------------------------------
     *  Additional edge cases
     * ------------------------------------------------------------- */

    @Test
    public void testResetBranchStateWhenAlreadyNull() {
        IfModel model = new IfModel();
        assertNull("Pre‑condition: branchState is null", model.getBranchState());
        model.resetBranchState(); // should stay null and not throw
        assertNull("After reset, branchState must still be null", model.getBranchState());
    }

    @Test
    public void testSetBranchStateWithNullEnum() {
        IfModel model = new IfModel();
        model.setBranchState((IfModel.BranchState) null);
        assertNull("Explicitly setting null enum must result in null state", model.getBranchState());
    }
}
