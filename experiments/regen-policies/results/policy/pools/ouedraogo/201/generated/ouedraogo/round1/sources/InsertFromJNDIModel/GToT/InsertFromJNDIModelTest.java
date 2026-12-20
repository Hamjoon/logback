package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

public class InsertFromJNDIModelTest {

    /* -------------------------------------------------
     * Helper methods
     * ------------------------------------------------- */
    private InsertFromJNDIModel createPopulatedModel(String as, String envEntryName, String scopeStr) {
        InsertFromJNDIModel m = new InsertFromJNDIModel();
        m.setAs(as);
        m.setEnvEntryName(envEntryName);
        m.setScopeStr(scopeStr);
        return m;
    }

    /* -------------------------------------------------
     * Tests for getters and setters
     * ------------------------------------------------- */
    @Test
    public void testAsGetterSetter() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull("Initial 'as' should be null", model.getAs());

        model.setAs("myVariable");
        assertEquals("Getter should return the value set by setter", "myVariable", model.getAs());

        model.setAs(null);
        assertNull("Setter should accept null values", model.getAs());

        model.setAs("");
        assertEquals("Empty string should be stored correctly", "", model.getAs());
    }

    @Test
    public void testEnvEntryNameGetterSetter() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull(model.getEnvEntryName());

        model.setEnvEntryName("java:comp/env/jdbc/MyDS");
        assertEquals("java:comp/env/jdbc/MyDS", model.getEnvEntryName());

        model.setEnvEntryName(null);
        assertNull(model.getEnvEntryName());

        model.setEnvEntryName("");
        assertEquals("", model.getEnvEntryName());
    }

    @Test
    public void testScopeStrGetterSetter() {
        InsertFromJNDIModel model = new InsertFromJNDIModel();
        assertNull(model.getScopeStr());

        model.setScopeStr("java:comp");
        assertEquals("java:comp", model.getScopeStr());

        model.setScopeStr(null);
        assertNull(model.getScopeStr());

        model.setScopeStr("");
        assertEquals("", model.getScopeStr());
    }

    /* -------------------------------------------------
     * Tests for makeNewInstance (protected)
     * ------------------------------------------------- */
    @Test
    public void testMakeNewInstanceCreatesSeparateObject() throws Exception {
        InsertFromJNDIModel original = createPopulatedModel("as1", "env1", "scope1");
        // Use reflection to access protected method
        java.lang.reflect.Method method = InsertFromJNDIModel.class.getDeclaredMethod("makeNewInstance");
        method.setAccessible(true);
        InsertFromJNDIModel copy = (InsertFromJNDIModel) method.invoke(original);

        assertNotSame("makeNewInstance should return a new instance", original, copy);
        // New instance should have default (null) fields
        assertNull(copy.getAs());
        assertNull(copy.getEnvEntryName());
        assertNull(copy.getScopeStr());
    }

    /* -------------------------------------------------
     * Tests for mirror (protected)
     * ------------------------------------------------- */
    @Test
    public void testMirrorCopiesAllFields() throws Exception {
        InsertFromJNDIModel source = createPopulatedModel("asSrc", "envSrc", "scopeSrc");
        InsertFromJNDIModel target = new InsertFromJNDIModel();

        // Invoke protected mirror
        java.lang.reflect.Method mirrorMethod = InsertFromJNDIModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        assertEquals("as field should be mirrored", source.getAs(), target.getAs());
        assertEquals("envEntryName field should be mirrored", source.getEnvEntryName(), target.getEnvEntryName());
        assertEquals("scopeStr field should be mirrored", source.getScopeStr(), target.getScopeStr());

        // Changing source after mirroring must not affect target
        source.setAs("changed");
        assertNotEquals("Target should remain unchanged after source is modified", source.getAs(), target.getAs());
    }

    /* -------------------------------------------------
     * Tests for equals()
     * ------------------------------------------------- */
    @Test
    public void testEqualsReflexive() {
        InsertFromJNDIModel model = createPopulatedModel("a", "b", "c");
        assertTrue("Object must be equal to itself", model.equals(model));
    }

    @Test
    public void testEqualsSymmetricAndTransitive() {
        InsertFromJNDIModel m1 = createPopulatedModel("a", "b", "c");
        InsertFromJNDIModel m2 = createPopulatedModel("a", "b", "c");
        InsertFromJNDIModel m3 = createPopulatedModel("a", "b", "c");

        // Symmetric
        assertTrue(m1.equals(m2));
        assertTrue(m2.equals(m1));

        // Transitive
        assertTrue(m1.equals(m2));
        assertTrue(m2.equals(m3));
        assertTrue(m1.equals(m3));
    }

    @Test
    public void testEqualsWithNullAndDifferentClass() {
        InsertFromJNDIModel model = createPopulatedModel("a", "b", "c");
        assertFalse("Equals should return false for null", model.equals(null));

        Model otherModel = new Model(); // plain Model, not InsertFromJNDIModel
        assertFalse("Equals should return false for different class", model.equals(otherModel));
    }

    @Test
    public void testEqualsDifferentFieldValues() {
        InsertFromJNDIModel base = createPopulatedModel("as", "env", "scope");

        InsertFromJNDIModel diffAs = createPopulatedModel("different", "env", "scope");
        assertFalse(base.equals(diffAs));

        InsertFromJNDIModel diffEnv = createPopulatedModel("as", "different", "scope");
        assertFalse(base.equals(diffEnv));

        InsertFromJNDIModel diffScope = createPopulatedModel("as", "env", "different");
        assertFalse(base.equals(diffScope));
    }

    @Test
    public void testEqualsWithNullFields() {
        InsertFromJNDIModel withNulls1 = createPopulatedModel(null, null, null);
        InsertFromJNDIModel withNulls2 = createPopulatedModel(null, null, null);
        assertTrue("Both objects have all null fields, should be equal", withNulls1.equals(withNulls2));
    }

    /* -------------------------------------------------
     * Tests for hashCode()
     * ------------------------------------------------- */
    @Test
    public void testHashCodeConsistencyWithEquals() {
        InsertFromJNDIModel m1 = createPopulatedModel("x", "y", "z");
        InsertFromJNDIModel m2 = createPopulatedModel("x", "y", "z");

        assertTrue(m1.equals(m2));
        assertEquals("Equal objects must have same hashCode", m1.hashCode(), m2.hashCode());
    }

    @Test
    public void testHashCodeChangesWhenFieldsChange() {
        InsertFromJNDIModel model = createPopulatedModel("a", "b", "c");
        int originalHash = model.hashCode();

        model.setAs("different");
        assertNotEquals("Hash code should change when a field changes", originalHash, model.hashCode());

        int afterAsChange = model.hashCode();
        model.setEnvEntryName("different");
        assertNotEquals("Hash code should change when another field changes", afterAsChange, model.hashCode());
    }

    @Test
    public void testHashCodeWithNullFields() {
        InsertFromJNDIModel model = new InsertFromJNDIModel(); // all fields null
        // The hashCode implementation uses Objects.hash, which handles nulls.
        // Just ensure it does not throw and returns a consistent value.
        int h1 = model.hashCode();
        int h2 = model.hashCode();
        assertEquals("Hash code should be consistent across calls", h1, h2);
    }

    /* -------------------------------------------------
     * Integration test with Model.duplicate (optional sanity check)
     * ------------------------------------------------- */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        InsertFromJNDIModel original = createPopulatedModel("asVal", "envVal", "scopeVal");
        Model duplicate = Model.duplicate(original);

        assertTrue("Duplicate should be equal to original", original.equals(duplicate));
        assertEquals("Duplicate should have same hashCode", original.hashCode(), duplicate.hashCode());
        assertNotSame("Duplicate should be a different instance", original, duplicate);
    }
}
