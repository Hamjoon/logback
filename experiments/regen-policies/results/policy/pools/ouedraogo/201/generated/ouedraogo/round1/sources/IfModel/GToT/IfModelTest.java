package ch.qos.logback.core.model.conditional;
import ch.qos.logback.core.model.conditional.IfModel.BranchState;


import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IfModelTest {

    /* --------------------------------------------------------------------- */
    /* Helper subclass to expose protected methods for testing                */
    /* --------------------------------------------------------------------- */
    private static class TestableIfModel extends IfModel {
        @Override
        public IfModel makeNewInstance() {
            return super.makeNewInstance();
        }

        @Override
        public void mirror(Model that) {
            super.mirror(that);
        }
    }

    /* --------------------------- 1. getCondition ------------------------ */
    @Test
    public void testGetCondition_DefaultIsNull() {
        IfModel im = new IfModel();
        assertNull("Condition should be null on a fresh instance", im.getCondition());
    }

    @Test
    public void testSetAndGetCondition_NonNull() {
        IfModel im = new IfModel();
        im.setCondition("foo");
        assertEquals("foo", im.getCondition());
    }

    @Test
    public void testSetAndGetCondition_EmptyString() {
        IfModel im = new IfModel();
        im.setCondition("");
        assertEquals("", im.getCondition());
    }

    @Test
    public void testSetAndGetCondition_Null() {
        IfModel im = new IfModel();
        im.setCondition(null);
        assertNull(im.getCondition());
    }

    /* --------------------------- 2. BranchState -------------------------- */
    @Test
    public void testGetBranchState_DefaultIsNull() {
        IfModel im = new IfModel();
        assertNull(im.getBranchState());
    }

    @Test
    public void testSetAndGetBranchState_AllEnumValues() {
        IfModel im = new IfModel();

        im.setBranchState(BranchState.IF_BRANCH);
        assertEquals(BranchState.IF_BRANCH, im.getBranchState());

        im.setBranchState(BranchState.ELSE_BRANCH);
        assertEquals(BranchState.ELSE_BRANCH, im.getBranchState());

        im.setBranchState(BranchState.IN_ERROR);
        assertEquals(BranchState.IN_ERROR, im.getBranchState());
    }

    @Test
    public void testSetBranchState_BooleanProxy_True() {
        IfModel im = new IfModel();
        im.setBranchState(true);
        assertEquals(BranchState.IF_BRANCH, im.getBranchState());
    }

    @Test
    public void testSetBranchState_BooleanProxy_False() {
        IfModel im = new IfModel();
        im.setBranchState(false);
        assertEquals(BranchState.ELSE_BRANCH, im.getBranchState());
    }

    @Test
    public void testResetBranchState() {
        IfModel im = new IfModel();
        im.setBranchState(BranchState.IF_BRANCH);
        im.resetBranchState();
        assertNull(im.getBranchState());
    }

    @Test
    public void testSetBranchState_ExplicitNull() {
        IfModel im = new IfModel();
        im.setBranchState((BranchState) null);
        assertNull(im.getBranchState());
    }

    /* --------------------------- 3. toString ----------------------------- */
    @Test
    public void testToString_WithNullCondition() {
        IfModel im = new IfModel();
        im.setCondition(null);
        String txt = im.toString();
        // Expected format: ClassName [condition="null"]
        assertThat(txt, startsWith("IfModel [condition=\""));
        assertThat(txt, endsWith("\"]"));
        assertThat(txt, containsString("null"));
    }

    @Test
    public void testToString_WithNonNullCondition() {
        IfModel im = new IfModel();
        im.setCondition("myCond");
        assertEquals("IfModel [condition=\"myCond\"]", im.toString());
    }

    /* --------------------------- 4. hashCode & equals ------------------- */
    @Test
    public void testHashCode_EqualityContract() {
        IfModel a = new IfModel();
        a.setCondition("c");
        a.setBranchState(BranchState.IF_BRANCH);

        IfModel b = new IfModel();
        b.setCondition("c");
        b.setBranchState(BranchState.IF_BRANCH);

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_ChangesWhenFieldsChange() {
        IfModel im = new IfModel();
        im.setCondition("first");
        im.setBranchState(BranchState.IF_BRANCH);
        int hash1 = im.hashCode();

        im.setCondition("second");
        int hash2 = im.hashCode();
        assertNotEquals(hash1, hash2);

        im.setCondition("first");
        im.setBranchState(BranchState.ELSE_BRANCH);
        int hash3 = im.hashCode();
        assertNotEquals(hash1, hash3);
    }

    @Test
    public void testEquals_Reflexive() {
        IfModel im = new IfModel();
        im.setCondition("x");
        im.setBranchState(BranchState.IF_BRANCH);
        assertTrue(im.equals(im));
    }

    @Test
    public void testEquals_SymmetricAndTransitive() {
        IfModel a = new IfModel();
        a.setCondition("x");
        a.setBranchState(BranchState.IF_BRANCH);

        IfModel b = new IfModel();
        b.setCondition("x");
        b.setBranchState(BranchState.IF_BRANCH);

        IfModel c = new IfModel();
        c.setCondition("x");
        c.setBranchState(BranchState.IF_BRANCH);

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        assertTrue(a.equals(c));
        assertTrue(b.equals(c));
        assertTrue(c.equals(a));
    }

    @Test
    public void testEquals_NullComparison() {
        IfModel im = new IfModel();
        assertFalse(im.equals(null));
    }

    @Test
    public void testEquals_DifferentClass() {
        IfModel im = new IfModel();
        Model other = new Model();   // plain Model, not an IfModel
        assertFalse(im.equals(other));
    }

    @Test
    public void testEquals_DifferentCondition() {
        IfModel a = new IfModel();
        a.setCondition("a");
        a.setBranchState(BranchState.IF_BRANCH);

        IfModel b = new IfModel();
        b.setCondition("b"); // different
        b.setBranchState(BranchState.IF_BRANCH);

        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_DifferentBranchState() {
        IfModel a = new IfModel();
        a.setCondition("same");
        a.setBranchState(BranchState.IF_BRANCH);

        IfModel b = new IfModel();
        b.setCondition("same");
        b.setBranchState(BranchState.ELSE_BRANCH); // different

        assertFalse(a.equals(b));
    }

    @Test
    public void testEquals_BothFieldsNull() {
        IfModel a = new IfModel(); // condition=null, branchState=null
        IfModel b = new IfModel();
        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    /* --------------------------- 5. Protected cloning helpers ----------- */
    @Test
    public void testMakeNewInstance_CreatesEmptyIfModel() {
        TestableIfModel im = new TestableIfModel();
        IfModel copy = im.makeNewInstance();
        assertNotNull(copy);
        assertTrue(copy instanceof IfModel);
        assertNull(copy.getCondition());
        assertNull(copy.getBranchState());
    }

    @Test
    public void testMirror_CopiesAllFields() {
        TestableIfModel source = new TestableIfModel();
        source.setCondition("mirror");
        source.setBranchState(BranchState.IN_ERROR);

        TestableIfModel target = new TestableIfModel();
        target.mirror(source);

        assertEquals(source.getCondition(), target.getCondition());
        assertEquals(source.getBranchState(), target.getBranchState());
        // also ensure super fields are mirrored – use Model's equals (which checks tag, lineNumber, etc.)
        assertTrue(source.equals(target));
    }

    @Test
    public void testDuplicateUtilityFromModel() {
        // Model.duplicate uses the protected mirror/makeNewInstance internally.
        IfModel original = new IfModel();
        original.setCondition("dup");
        original.setBranchState(BranchState.IF_BRANCH);

        Model dup = Model.duplicate(original);
        assertTrue(dup instanceof IfModel);
        IfModel dupIf = (IfModel) dup;
        assertEquals(original, dupIf);
        assertEquals(original.getCondition(), dupIf.getCondition());
        assertEquals(original.getBranchState(), dupIf.getBranchState());
    }
}
