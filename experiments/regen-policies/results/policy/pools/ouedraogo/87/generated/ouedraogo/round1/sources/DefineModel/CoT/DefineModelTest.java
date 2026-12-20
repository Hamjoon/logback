/**
 * Test suite for {@link ch.qos.logback.core.model.DefineModel}
 *
 * The test file follows the requested steps:
 * 1. List all public (and protected) methods of DefineModel with signatures.
 * 2. Provide a basic test case for each method.
 * 3. Identify edge‑case and exception scenarios.
 * 4. Add dedicated tests for those scenarios.
 * 5. Merge everything into a single JUnit‑4 test class.
 */

package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;

/**
 * 1. PUBLIC / PROTECTED METHODS OF DefineModel
 *
 *   protected DefineModel makeNewInstance()
 *   protected void mirror(Model that)
 *   public String getScopeStr()
 *   public void setScopeStr(String scopeStr)
 *   public int hashCode()
 *   public boolean equals(Object obj)
 *
 * (Inherited public methods such as getName(), setName(), etc. are not part of
 *  DefineModel's own API and therefore are not listed here.)
 */
public class DefineModelTest {

    /** Helper to create a fresh instance with optional name and scope. */
    private DefineModel createModel(String name, String scope) {
        DefineModel dm = new DefineModel();
        if (name != null) {
            dm.setName(name);
        }
        dm.setScopeStr(scope);
        return dm;
    }

    // -------------------------------------------------------------------------
    // 2. BASIC TEST CASES FOR EACH METHOD
    // -------------------------------------------------------------------------

    @Test
    public void testGetSetScopeStr_basic() {
        DefineModel dm = new DefineModel();
        assertNull("Initial scope should be null", dm.getScopeStr());

        dm.setScopeStr("myScope");
        assertEquals("Scope should be set correctly", "myScope", dm.getScopeStr());
    }

    @Test
    public void testHashCode_consistencyWithEquals() {
        DefineModel dm1 = createModel("test", "scopeA");
        DefineModel dm2 = createModel("test", "scopeA");

        assertTrue("Objects with same state must be equal", dm1.equals(dm2));
        assertEquals("Equal objects must have same hashCode", dm1.hashCode(), dm2.hashCode());
    }

    @Test
    public void testEquals_basic() {
        DefineModel dm1 = createModel("alpha", "beta");
        DefineModel dm2 = createModel("alpha", "beta");
        DefineModel dm3 = createModel("alpha", "different");

        assertTrue(dm1.equals(dm2));
        assertFalse(dm1.equals(dm3));
    }

    @Test
    public void testMakeNewInstance_returnsNewDefineModel() throws Exception {
        // Use reflection because the method is protected.
        Method makeNewInstance = DefineModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstance.setAccessible(true);
        DefineModel original = new DefineModel();
        DefineModel newInstance = (DefineModel) makeNewInstance.invoke(original);

        assertNotNull(newInstance);
        assertNotSame("makeNewInstance should create a new object", original, newInstance);
        assertTrue("Returned instance must be of type DefineModel", newInstance instanceof DefineModel);
    }

    @Test
    public void testMirror_copiesAllFields() throws Exception {
        // Prepare source object with distinct values
        DefineModel source = createModel("sourceName", "sourceScope");
        source.setClassName("sourceClass");
        source.setTag("sourceTag");
        source.setLineNumber(42);

        // Destination object with different initial values
        DefineModel destination = createModel("destName", "destScope");
        destination.setClassName("destClass");
        destination.setTag("destTag");
        destination.setLineNumber(99);

        // Invoke protected mirror via reflection
        Method mirror = DefineModel.class.getDeclaredMethod("mirror", Model.class);
        mirror.setAccessible(true);
        mirror.invoke(destination, source);

        // Verify that fields defined in DefineModel are copied
        assertEquals("Scope should be mirrored", source.getScopeStr(), destination.getScopeStr());

        // Verify that super class fields are also mirrored (via super.mirror call)
        assertEquals("Name should be mirrored", source.getName(), destination.getName());
        assertEquals("ClassName should be mirrored", source.getClassName(), destination.getClassName());
        assertEquals("Tag should be mirrored", source.getTag(), destination.getTag());
        assertEquals("LineNumber should be mirrored", source.getLineNumber(), destination.getLineNumber());
    }

    // -------------------------------------------------------------------------
    // 3. EDGE CASES & EXCEPTION SCENARIOS
    // -------------------------------------------------------------------------

    /**
     * Edge cases identified:
     *  - setScopeStr(null) and getScopeStr() returns null.
     *  - equals(null) must return false.
     *  - equals with different class must return false.
     *  - equals when both scopeStr are null.
     *  - hashCode when scopeStr is null (should not throw NPE).
     *  - mirror when source has null scopeStr.
     *  - makeNewInstance invoked on a subclass (still returns DefineModel).
     */

    // -------------------------------------------------------------------------
    // 4. DEDICATED TESTS FOR EDGE CASES
    // -------------------------------------------------------------------------

    @Test
    public void testSetScopeStr_nullValue() {
        DefineModel dm = new DefineModel();
        dm.setScopeStr(null);
        assertNull("Scope should be null after setting null", dm.getScopeStr());
    }

    @Test
    public void testEquals_withNullObject() {
        DefineModel dm = createModel("name", "scope");
        assertFalse("equals(null) must return false", dm.equals(null));
    }

    @Test
    public void testEquals_withDifferentClass() {
        DefineModel dm = createModel("name", "scope");
        String other = "I am not a DefineModel";
        assertFalse("equals(Object of different class) must return false", dm.equals(other));
    }

    @Test
    public void testEquals_bothScopeNull() {
        DefineModel dm1 = createModel("sameName", null);
        DefineModel dm2 = createModel("sameName", null);
        assertTrue("Objects with null scopes but same other fields should be equal", dm1.equals(dm2));
        assertEquals("Hash codes must match for equal objects with null scope", dm1.hashCode(), dm2.hashCode());
    }

    @Test
    public void testHashCode_whenScopeIsNull() {
        DefineModel dm = createModel("nameOnly", null);
        // No exception should be thrown; just ensure a deterministic value is produced.
        int hash = dm.hashCode();
        // Hash code should be consistent across multiple calls.
        assertEquals(hash, dm.hashCode());
    }

    @Test
    public void testMirror_sourceHasNullScope() throws Exception {
        DefineModel source = createModel("src", null);
        DefineModel dest = createModel("dest", "nonNullScope");

        Method mirror = DefineModel.class.getDeclaredMethod("mirror", Model.class);
        mirror.setAccessible(true);
        mirror.invoke(dest, source);

        assertNull("Destination scope should become null after mirroring source with null scope",
                dest.getScopeStr());
    }

    @Test
    public void testMakeNewInstance_onSubclass_returnsDefineModel() throws Exception {
        // Create an anonymous subclass to test protected inheritance behavior
        class SubDefineModel extends DefineModel {}
        SubDefineModel sub = new SubDefineModel();

        Method makeNewInstance = DefineModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstance.setAccessible(true);
        DefineModel result = (DefineModel) makeNewInstance.invoke(sub);

        assertNotNull(result);
        assertTrue("Result must be instance of DefineModel", result instanceof DefineModel);
        assertFalse("Result should not be instance of the subclass", result instanceof SubDefineModel);
    }

    // -------------------------------------------------------------------------
    // 5. REFLECTION-BASED TEST TO ENSURE PROTECTED METHODS ARE DECLARED AS EXPECTED
    // -------------------------------------------------------------------------

    @Test
    public void testProtectedMethodsVisibility() {
        Method makeNewInstance = null;
        Method mirror = null;
        try {
            makeNewInstance = DefineModel.class.getDeclaredMethod("makeNewInstance");
            mirror = DefineModel.class.getDeclaredMethod("mirror", Model.class);
        } catch (NoSuchMethodException e) {
            fail("Expected protected methods not found: " + e.getMessage());
        }

        assertTrue("makeNewInstance should be protected",
                Modifier.isProtected(makeNewInstance.getModifiers()));
        assertTrue("mirror should be protected",
                Modifier.isProtected(mirror.getModifiers()));
    }
}
