package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class IfModelTest {

    /* -------------------------------------------------------------
     * 1. makeNewInstance()
     * ------------------------------------------------------------- */
    @Test
    public void makeNewInstance_returnsDistinctInstance() {
        IfModel original = new IfModel();
        original.setCondition("original");
        original.setBranchState(IfModel.BranchState.IF_BRANCH);

        IfModel copy = original.makeNewInstance();
        assertNotNull(copy);
        assertNotSame(original, copy);
        // new instance should have default (null) fields
        assertNull(copy.getCondition());
        assertNull(copy.getBranchState());
    }

    /* -------------------------------------------------------------
     * 2. mirror()
     * ------------------------------------------------------------- */
    @Test
    public void mirror_copiesAllFieldsIncludingNulls() {
        IfModel source = new IfModel();
        source.setCondition("srcCond");
        source.setBranchState(IfModel.BranchState.ELSE_BRANCH);

        IfModel target = new IfModel();
        target.setCondition("oldCond");
        target.setBranchState(IfModel.BranchState.IF_BRANCH);

        target.mirror(source);
        assertEquals("srcCond", target.getCondition());
        assertEquals(IfModel.BranchState.ELSE_BRANCH, target.getBranchState());

        // now mirror with null fields
        source.setCondition(null);
        source.setBranchState(null);
        target.mirror(source);
        assertNull(target.getCondition());
        assertNull(target.getBranchState());
    }

    /* -------------------------------------------------------------
     * 3. getCondition / setCondition
     * ------------------------------------------------------------- */
    @Test
    public void conditionGetterSetter_roundTrip() {
        IfModel im = new IfModel();

        // normal string
        im.setCondition("myCondition");
        assertEquals("myCondition", im.getCondition());

        // null value
        im.setCondition(null);
        assertNull(im.getCondition());
    }

    /* -------------------------------------------------------------
     * 4. getBranchState / setBranchState(BranchState)
     * ------------------------------------------------------------- */
    @Test
    public void branchStateGetterSetter_roundTrip() {
        IfModel im = new IfModel();

        im.setBranchState(IfModel.BranchState.IN_ERROR);
        assertEquals(IfModel.BranchState.IN_ERROR, im.getBranchState());

        im.setBranchState(null);
        assertNull(im.getBranchState());
    }

    /* -------------------------------------------------------------
     * 5. setBranchState(boolean)
     * ------------------------------------------------------------- */
    @Test
    public void setBranchState_booleanMapsCorrectly() {
        IfModel im = new IfModel();

        im.setBranchState(true);
        assertEquals(IfModel.BranchState.IF_BRANCH, im.getBranchState());

        im.setBranchState(false);
        assertEquals(IfModel.BranchState.ELSE_BRANCH, im.getBranchState());
    }

    /* -------------------------------------------------------------
     * 6. resetBranchState()
     * ------------------------------------------------------------- */
    @Test
    public void resetBranchState_setsNull() {
        IfModel im = new IfModel();
        im.setBranchState(IfModel.BranchState.IF_BRANCH);
        im.resetBranchState();
        assertNull(im.getBranchState());
    }

    /* -------------------------------------------------------------
     * 7. toString()
     * ------------------------------------------------------------- */
    @Test
    public void toString_containsClassNameAndCondition() {
        IfModel im = new IfModel();
        im.setCondition("testCond");
        String s = im.toString();
        assertThat(s, startsWith("IfModel"));
        assertThat(s, containsString("condition=\"testCond\""));

        // null condition should be rendered as the string "null"
        im.setCondition(null);
        s = im.toString();
        assertThat(s, containsString("condition=\"null\""));
    }

    /* -------------------------------------------------------------
     * 8. equals() – various scenarios
     * ------------------------------------------------------------- */
    @Test
    public void equals_selfIsTrue() {
        IfModel im = new IfModel();
        im.setCondition("c");
        im.setBranchState(IfModel.BranchState.IF_BRANCH);
        assertTrue(im.equals(im));
    }

    @Test
    public void equals_equalObjects() {
        IfModel a = new IfModel();
        a.setCondition("c");
        a.setBranchState(IfModel.BranchState.IF_BRANCH);

        IfModel b = new IfModel();
        b.setCondition("c");
        b.setBranchState(IfModel.BranchState.IF_BRANCH);

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    @Test
    public void equals_differentCondition() {
        IfModel a = new IfModel();
        a.setCondition("c1");
        a.setBranchState(IfModel.BranchState.IF_BRANCH);

        IfModel b = new IfModel();
        b.setCondition("c2");
        b.setBranchState(IfModel.BranchState.IF_BRANCH);

        assertFalse(a.equals(b));
    }

    @Test
    public void equals_differentBranchState() {
        IfModel a = new IfModel();
        a.setCondition("c");
        a.setBranchState(IfModel.BranchState.IF_BRANCH);

        IfModel b = new IfModel();
        b.setCondition("c");
        b.setBranchState(IfModel.BranchState.ELSE_BRANCH);

        assertFalse(a.equals(b));
    }

    @Test
    public void equals_nullOrOtherClass() {
        IfModel im = new IfModel();
        assertFalse(im.equals(null));
        assertFalse(im.equals("someString"));
    }

    @Test
    public void equals_withNullFields() {
        IfModel a = new IfModel(); // both fields null
        IfModel b = new IfModel(); // both fields null
        assertTrue(a.equals(b));
    }

    /* -------------------------------------------------------------
     * 9. hashCode() – consistency with equals()
     * ------------------------------------------------------------- */
    @Test
    public void hashCode_consistentWithEquals() {
        IfModel a = new IfModel();
        a.setCondition("c");
        a.setBranchState(IfModel.BranchState.IF_BRANCH);

        IfModel b = new IfModel();
        b.setCondition("c");
        b.setBranchState(IfModel.BranchState.IF_BRANCH);

        assertEquals(a.hashCode(), b.hashCode());

        // change a field – hash should change
        b.setBranchState(IfModel.BranchState.ELSE_BRANCH);
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /* -------------------------------------------------------------
     * 10. hashCode does not throw when fields are null
     * ------------------------------------------------------------- */
    @Test
    public void hashCode_handlesNullFields() {
        IfModel im = new IfModel(); // condition & branchState are null
        // just ensure we can call it without NPE
        int hc = im.hashCode();
        // no particular value is mandated – just that the call succeeds
        assertTrue(hc != 0 || hc == 0); // dummy assertion to silence warnings
    }
}
