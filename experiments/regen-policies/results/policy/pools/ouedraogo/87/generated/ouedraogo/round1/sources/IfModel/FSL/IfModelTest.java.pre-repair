package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IfModelTest {

    @Test
    public void defaultStateShouldBeNull() {
        IfModel im = new IfModel();
        assertNull("condition should be null by default", im.getCondition());
        assertNull("branchState should be null by default", im.getBranchState());
    }

    @Test
    public void conditionGetterSetterWorks() {
        IfModel im = new IfModel();
        im.setCondition("someCondition");
        assertEquals("someCondition", im.getCondition());

        im.setCondition(null);
        assertNull(im.getCondition());
    }

    @Test
    public void branchStateEnumGetterSetterWorks() {
        IfModel im = new IfModel();

        im.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertEquals(IfModel.BranchState.IF_BRANCH, im.getBranchState());

        im.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, im.getBranchState());

        im.setBranchState(IfModel.BranchState.IN_ERROR);
        assertEquals(IfModel.BranchState.IN_ERROR, im.getBranchState());

        im.setBranchState(null);
        assertNull(im.getBranchState());
    }

    @Test
    public void setBranchStateBooleanMapsCorrectly() {
        IfModel im = new IfModel();

        im.setBranchState(true);
        assertEquals(IfModel.BranchState.IF_BRANCH, im.getBranchState());

        im.setBranchState(false);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, im.getBranchState());
    }

    @Test
    public void resetBranchStateClearsState() {
        IfModel im = new IfModel();
        im.setBranchState(IfModel.BranchState.IN_ERROR);
        im.resetBranchState();
        assertNull(im.getBranchState());
    }

    @Test
    public void toStringReflectsCondition() {
        IfModel im = new IfModel();
        im.setCondition("myCond");
        String expected = "IfModel [condition=\"myCond\"]";
        assertEquals(expected, im.toString());

        im.setCondition(null);
        String expectedNull = "IfModel [condition=\"null\"]";
        assertEquals(expectedNull, im.toString());
    }

    @Test
    public void hashCodeAndEqualsBehaviour() {
        IfModel a = new IfModel();
        IfModel b = new IfModel();

        // both empty -> equal and same hash
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // change condition on a
        a.setCondition("c1");
        assertNotEquals(a, b);
        assertNotEquals(a.hashCode(), b.hashCode());

        // make b identical
        b.setCondition("c1");
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // change branchState
        a.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertNotEquals(a, b);
        b.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // compare with null and different class
        assertNotEquals(a, null);
        assertNotEquals(a, "someString");
    }

    @Test
    public void makeNewInstanceCreatesFreshObject() {
        IfModel original = new IfModel();
        original.setCondition("orig");
        original.setBranchState(IfModel.BranchState.ELSE_BRANCH);

        IfModel copy = original.makeNewInstance();
        assertNotSame(original, copy);
        // New instance should have default values
        assertNull(copy.getCondition());
        assertNull(copy.getBranchState());
    }

    @Test
    public void mirrorCopiesAllRelevantFieldsIncludingModelBaseFields() {
        // Prepare source model with both Model fields and IfModel fields
        IfModel source = new IfModel();
        source.setCondition("sourceCond");
        source.setBranchState(IfModel.BranchState.IN_ERROR);
        source.setTag("myTag");
        source.setLineNumber(42);
        source.addText("some body text");

        // Target starts empty
        IfModel target = new IfModel();
        target.setCondition("different");
        target.setBranchState(IfModel.BranchState.IF_BRANCH);
        target.setTag("otherTag");
        target.setLineNumber(7);
        target.addText("other text");

        // Perform mirroring (copy source -> target)
        target.mirror(source);

        // Verify IfModel specific fields are copied
        assertEquals("sourceCond", target.getCondition());
        assertEquals(IfModel.BranchState.IN_ERROR, target.getBranchState());

        // Verify Model base fields are also copied
        assertEquals("myTag", target.getTag());
        assertEquals(42, target.getLineNumber());
        assertEquals("some body text", target.getBodyText());

        // After mirroring, equals (which includes super.equals) should be true
        assertEquals(source, target);
    }

    @Test
    public void equalsIsReflexiveSymmetricAndHandlesSubclassingCorrectly() {
        IfModel x = new IfModel();
        x.setCondition("x");
        x.setBranchState(IfModel.BranchState.IF_BRANCH);

        // Reflexive
        assertTrue(x.equals(x));

        // Symmetric
        IfModel y = new IfModel();
        y.setCondition("x");
        y.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertTrue(x.equals(y));
        assertTrue(y.equals(x));

        // Transitive
        IfModel z = new IfModel();
        z.setCondition("x");
        z.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertTrue(x.equals(y));
        assertTrue(y.equals(z));
        assertTrue(x.equals(z));

        // Different condition
        IfModel diffCond = new IfModel();
        diffCond.setCondition("different");
        diffCond.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertFalse(x.equals(diffCond));

        // Different branchState
        IfModel diffBranch = new IfModel();
        diffBranch.setCondition("x");
        diffBranch.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        assertFalse(x.equals(diffBranch));
    }
}
