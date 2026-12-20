package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * Comprehensive JUnit 4 test suite for {@link PropertyModel}.
 *
 * The test cases cover:
 * <ul>
 *   <li>All public getters and setters (basic functionality).</li>
 *   <li>Protected {@code makeNewInstance()} and {@code mirror(...)} behaviour.</li>
 *   <li>Correct implementation of {@code equals(Object)} and {@code hashCode()}.</li>
 *   <li>Edge‑cases such as {@code null} values, empty strings and comparison with different types.</li>
 * </ul>
 */
public class PropertyModelTest {

    /* ---------------------------------------------------------------------- */
    /* Helper methods                                                         */
    /* ---------------------------------------------------------------------- */

    /**
     * Creates a {@link PropertyModel} populated with the supplied values.
     */
    private PropertyModel createPopulatedModel(String name,
                                               String value,
                                               String scopeStr,
                                               String file,
                                               String resource) {
        PropertyModel pm = new PropertyModel();
        pm.setName(name);
        pm.setValue(value);
        pm.setScopeStr(scopeStr);
        pm.setFile(file);
        pm.setResource(resource);
        return pm;
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for getters and setters                                          */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testGetSetValue() {
        PropertyModel pm = new PropertyModel();
        assertNull(pm.getValue());

        pm.setValue("myValue");
        assertEquals("myValue", pm.getValue());

        pm.setValue(null);
        assertNull(pm.getValue());
    }

    @Test
    public void testGetSetScopeStr() {
        PropertyModel pm = new PropertyModel();
        assertNull(pm.getScopeStr());

        pm.setScopeStr("local");
        assertEquals("local", pm.getScopeStr());

        pm.setScopeStr("");
        assertEquals("", pm.getScopeStr());

        pm.setScopeStr(null);
        assertNull(pm.getScopeStr());
    }

    @Test
    public void testGetSetFile() {
        PropertyModel pm = new PropertyModel();
        assertNull(pm.getFile());

        pm.setFile("config.xml");
        assertEquals("config.xml", pm.getFile());

        pm.setFile("");
        assertEquals("", pm.getFile());

        pm.setFile(null);
        assertNull(pm.getFile());
    }

    @Test
    public void testGetSetResource() {
        PropertyModel pm = new PropertyModel();
        assertNull(pm.getResource());

        pm.setResource("classpath:my.properties");
        assertEquals("classpath:my.properties", pm.getResource());

        pm.setResource("");
        assertEquals("", pm.getResource());

        pm.setResource(null);
        assertNull(pm.getResource());
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for protected makeNewInstance()                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() throws Exception {
        PropertyModel original = new PropertyModel();
        original.setName("orig");
        original.setValue("val");
        original.setScopeStr("global");
        original.setFile("file.txt");
        original.setResource("res");

        // Use reflection to access the protected method
        java.lang.reflect.Method m = PropertyModel.class.getDeclaredMethod("makeNewInstance");
        m.setAccessible(true);
        PropertyModel copy = (PropertyModel) m.invoke(original);

        // The new instance should be a different object with all fields null (default state)
        assertNotSame(original, copy);
        assertNull(copy.getName());
        assertNull(copy.getValue());
        assertNull(copy.getScopeStr());
        assertNull(copy.getFile());
        assertNull(copy.getResource());
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for protected mirror(Model)                                       */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testMirrorCopiesAllFields() throws Exception {
        PropertyModel source = createPopulatedModel("srcName", "srcValue", "srcScope", "srcFile", "srcRes");

        PropertyModel target = new PropertyModel();
        target.setName("targetName"); // different initial state to ensure overwrite

        // Access protected mirror via reflection
        java.lang.reflect.Method mirrorMethod = PropertyModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        // Verify that all fields have been copied
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getValue(), target.getValue());
        assertEquals(source.getScopeStr(), target.getScopeStr());
        assertEquals(source.getFile(), target.getFile());
        assertEquals(source.getResource(), target.getResource());
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for equals(Object)                                               */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testEqualsReflexive() {
        PropertyModel pm = createPopulatedModel("name", "val", "scope", "file", "res");
        assertTrue(pm.equals(pm));
    }

    @Test
    public void testEqualsSymmetricAndTransitive() {
        PropertyModel a = createPopulatedModel("n", "v", "s", "f", "r");
        PropertyModel b = createPopulatedModel("n", "v", "s", "f", "r");
        PropertyModel c = createPopulatedModel("n", "v", "s", "f", "r");

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsWithNull() {
        PropertyModel pm = createPopulatedModel("n", "v", "s", "f", "r");
        assertFalse(pm.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        PropertyModel pm = new PropertyModel();
        assertFalse(pm.equals("some string"));
    }

    @Test
    public void testEqualsDifferentFieldValues() {
        PropertyModel base = createPopulatedModel("n", "v", "s", "f", "r");

        PropertyModel diffName = createPopulatedModel("different", "v", "s", "f", "r");
        assertFalse(base.equals(diffName));

        PropertyModel diffValue = createPopulatedModel("n", "different", "s", "f", "r");
        assertFalse(base.equals(diffValue));

        PropertyModel diffScope = createPopulatedModel("n", "v", "different", "f", "r");
        assertFalse(base.equals(diffScope));

        PropertyModel diffFile = createPopulatedModel("n", "v", "s", "different", "r");
        assertFalse(base.equals(diffFile));

        PropertyModel diffResource = createPopulatedModel("n", "v", "s", "f", "different");
        assertFalse(base.equals(diffResource));
    }

    @Test
    public void testEqualsWithNullFields() {
        PropertyModel a = createPopulatedModel(null, null, null, null, null);
        PropertyModel b = createPopulatedModel(null, null, null, null, null);
        assertTrue(a.equals(b));

        // Change a single field to non‑null
        a.setValue("val");
        assertFalse(a.equals(b));
        b.setValue("val");
        assertTrue(a.equals(b));
    }

    /* ---------------------------------------------------------------------- */
    /* Tests for hashCode()                                                   */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testHashCodeConsistencyWithEquals() {
        PropertyModel a = createPopulatedModel("n", "v", "s", "f", "r");
        PropertyModel b = createPopulatedModel("n", "v", "s", "f", "r");

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeChangesWhenFieldsChange() {
        PropertyModel pm = createPopulatedModel("n", "v", "s", "f", "r");
        int originalHash = pm.hashCode();

        pm.setValue("newValue");
        assertNotEquals(originalHash, pm.hashCode());

        int afterValueChange = pm.hashCode();
        pm.setFile("newFile");
        assertNotEquals(afterValueChange, pm.hashCode());
    }

    @Test
    public void testHashCodeWithAllNullFields() {
        PropertyModel pm = new PropertyModel(); // all fields null, name also null by default
        // The hashCode should still be deterministic (no NPE)
        int hash = pm.hashCode();
        // Calling again must give the same result
        assertEquals(hash, pm.hashCode());
    }

    /* ---------------------------------------------------------------------- */
    /* Additional sanity checks                                                */
    /* ---------------------------------------------------------------------- */

    @Test
    public void testToStringDoesNotThrow() {
        PropertyModel pm = new PropertyModel();
        // toString is inherited from Model; ensure it executes without exception
        assertNotNull(pm.toString());
    }

    @Test
    public void testDuplicateFromModelSuperclass() {
        // Model.duplicate returns a shallow copy using mirror; ensure it works for PropertyModel
        PropertyModel original = createPopulatedModel("dupName", "dupVal", "dupScope", "dupFile", "dupRes");
        Model duplicate = Model.duplicate(original);
        assertTrue(duplicate instanceof PropertyModel);
        PropertyModel copy = (PropertyModel) duplicate;

        // Verify fields are equal
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getValue(), copy.getValue());
        assertEquals(original.getScopeStr(), copy.getScopeStr());
        assertEquals(original.getFile(), copy.getFile());
        assertEquals(original.getResource(), copy.getResource());

        // Ensure they are distinct objects
        assertNotSame(original, copy);
    }
}
