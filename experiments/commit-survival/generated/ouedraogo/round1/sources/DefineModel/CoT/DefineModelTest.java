package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefineModelTest {

    /**
     * List of public methods in DefineModel:
     * 
     * 1. public String getScopeStr()
     * 2. public void setScopeStr(String scopeStr)
     * 3. public int hashCode()
     * 4. public boolean equals(Object obj)
     */

    // -----------------------------------------------------------------
    // Basic getter / setter tests
    // -----------------------------------------------------------------
    @Test
    public void testGetSetScopeStr() {
        DefineModel dm = new DefineModel();
        assertNull("Initially scopeStr should be null", dm.getScopeStr());

        dm.setScopeStr("session");
        assertEquals("Getter should return the value set by setter", "session", dm.getScopeStr());

        dm.setScopeStr(null);
        assertNull("Setter should accept null values", dm.getScopeStr());
    }

    // -----------------------------------------------------------------
    // Equality tests
    // -----------------------------------------------------------------
    @Test
    public void testEqualsReflexive() {
        DefineModel dm = new DefineModel();
        dm.setName("myDefine");
        dm.setScopeStr("request");
        assertTrue("Object must be equal to itself", dm.equals(dm));
    }

    @Test
    public void testEqualsNull() {
        DefineModel dm = new DefineModel();
        assertFalse("Object must not be equal to null", dm.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        DefineModel dm = new DefineModel();
        String other = "some string";
        assertFalse("DefineModel must not be equal to an instance of another class", dm.equals(other));
    }

    @Test
    public void testEqualsDifferentScopeStr() {
        DefineModel dm1 = new DefineModel();
        dm1.setName("myDefine");
        dm1.setScopeStr("request");

        DefineModel dm2 = new DefineModel();
        dm2.setName("myDefine");
        dm2.setScopeStr("session");

        assertFalse("Objects with different scopeStr should not be equal", dm1.equals(dm2));
    }

    @Test
    public void testEqualsDifferentName() {
        DefineModel dm1 = new DefineModel();
        dm1.setName("defineA");
        dm1.setScopeStr("request");

        DefineModel dm2 = new DefineModel();
        dm2.setName("defineB");
        dm2.setScopeStr("request");

        assertFalse("Objects with different name (inherited) should not be equal", dm1.equals(dm2));
    }

    @Test
    public void testEqualsBothNullScopeStr() {
        DefineModel dm1 = new DefineModel();
        dm1.setName("define");
        dm1.setScopeStr(null);

        DefineModel dm2 = new DefineModel();
        dm2.setName("define");
        dm2.setScopeStr(null);

        assertTrue("Objects with same name and both null scopeStr should be equal", dm1.equals(dm2));
    }

    @Test
    public void testEqualsSameValues() {
        DefineModel dm1 = new DefineModel();
        dm1.setName("define");
        dm1.setScopeStr("request");

        DefineModel dm2 = new DefineModel();
        dm2.setName("define");
        dm2.setScopeStr("request");

        assertTrue("Objects with identical fields must be equal", dm1.equals(dm2));
    }

    // -----------------------------------------------------------------
    // hashCode contract tests
    // -----------------------------------------------------------------
    @Test
    public void testHashCodeConsistencyWithEquals() {
        DefineModel dm1 = new DefineModel();
        dm1.setName("define");
        dm1.setScopeStr("request");

        DefineModel dm2 = new DefineModel();
        dm2.setName("define");
        dm2.setScopeStr("request");

        assertTrue("Objects that are equal must have same hashCode", dm1.equals(dm2));
        assertEquals("HashCodes must be equal for equal objects", dm1.hashCode(), dm2.hashCode());
    }

    @Test
    public void testHashCodeChangesWhenScopeStrChanges() {
        DefineModel dm = new DefineModel();
        dm.setName("define");
        dm.setScopeStr("request");
        int hash1 = dm.hashCode();

        dm.setScopeStr("session");
        int hash2 = dm.hashCode();

        assertNotEquals("Changing scopeStr should affect hashCode", hash1, hash2);
    }

    // -----------------------------------------------------------------
    // Protected method tests (makeNewInstance and mirror) via a test‑specific subclass
    // -----------------------------------------------------------------
    private static class TestableDefineModel extends DefineModel {
        @Override
        public DefineModel makeNewInstance() {
            return super.makeNewInstance();
        }

        @Override
        public void mirror(Model that) {
            super.mirror(that);
        }
    }

    @Test
    public void testMakeNewInstanceCreatesDefineModel() {
        TestableDefineModel dm = new TestableDefineModel();
        DefineModel newInstance = dm.makeNewInstance();
        assertNotNull("makeNewInstance should not return null", newInstance);
        assertTrue("makeNewInstance should return an instance of DefineModel", newInstance instanceof DefineModel);
    }

    @Test
    public void testMirrorCopiesScopeStr() {
        TestableDefineModel source = new TestableDefineModel();
        source.setName("source");
        source.setScopeStr("request");

        TestableDefineModel target = new TestableDefineModel();
        target.setName("target");
        target.setScopeStr("session");

        // Perform mirror
        target.mirror(source);

        // Verify that name (handled by super.mirror) and scopeStr are copied
        assertEquals("Name should be mirrored from source to target", source.getName(), target.getName());
        assertEquals("ScopeStr should be mirrored from source to target", source.getScopeStr(), target.getScopeStr());
    }

    // -----------------------------------------------------------------
    // toString inherited behavior sanity check (optional)
    // -----------------------------------------------------------------
    @Test
    public void testToStringContainsClassNameAndName() {
        DefineModel dm = new DefineModel();
        dm.setName("myDefine");
        dm.setScopeStr("request");
        String str = dm.toString();
        assertThat(str, allOf(containsString("DefineModel"), containsString("myDefine")));
    }
}
