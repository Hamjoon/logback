package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PropertyModelTest {

    /* --------------------------------------------------------------
       Helper to create a fully populated PropertyModel instance
       -------------------------------------------------------------- */
    private PropertyModel createPopulatedModel() {
        PropertyModel pm = new PropertyModel();
        pm.setName("myName");
        pm.setValue("someValue");
        pm.setScopeStr("local");
        pm.setFile("/tmp/config.xml");
        pm.setResource("classpath:myresource");
        return pm;
    }

    /* --------------------------------------------------------------
       makeNewInstance()
       -------------------------------------------------------------- */
    @Test
    public void testMakeNewInstance() {
        PropertyModel original = new PropertyModel();
        PropertyModel copy = original.makeNewInstance();
        assertNotNull(copy);
        assertNotSame(original, copy);
        // new instance should be empty (all fields null)
        assertNull(copy.getName());
        assertNull(copy.getValue());
        assertNull(copy.getScopeStr());
        assertNull(copy.getFile());
        assertNull(copy.getResource());
    }

    /* --------------------------------------------------------------
       mirror(Model)
       -------------------------------------------------------------- */
    @Test
    public void testMirrorCopiesAllFields() {
        PropertyModel source = createPopulatedModel();

        PropertyModel target = new PropertyModel(); // empty target
        target.mirror(source); // protected, but same package

        // inherited name
        assertEquals(source.getName(), target.getName());

        // PropertyModel specific fields
        assertEquals(source.getValue(), target.getValue());
        assertEquals(source.getScopeStr(), target.getScopeStr());
        assertEquals(source.getFile(), target.getFile());
        assertEquals(source.getResource(), target.getResource());
    }

    @Test(expected = NullPointerException.class)
    public void testMirrorWithNullThrowsNPE() {
        PropertyModel target = new PropertyModel();
        target.mirror(null); // should NPE before cast
    }

    @Test(expected = ClassCastException.class)
    public void testMirrorWithWrongTypeThrowsCCE() {
        PropertyModel target = new PropertyModel();
        Model wrong = new Model(); // plain Model, not a PropertyModel
        target.mirror(wrong); // cast to PropertyModel will fail
    }

    /* --------------------------------------------------------------
       Getters / Setters – basic functionality and null handling
       -------------------------------------------------------------- */
    @Test
    public void testValueGetterSetter() {
        PropertyModel pm = new PropertyModel();
        pm.setValue("v1");
        assertEquals("v1", pm.getValue());

        pm.setValue(null);
        assertNull(pm.getValue());
    }

    @Test
    public void testScopeStrGetterSetter() {
        PropertyModel pm = new PropertyModel();
        pm.setScopeStr("global");
        assertEquals("global", pm.getScopeStr());

        pm.setScopeStr("");
        assertEquals("", pm.getScopeStr());

        pm.setScopeStr(null);
        assertNull(pm.getScopeStr());
    }

    @Test
    public void testFileGetterSetter() {
        PropertyModel pm = new PropertyModel();
        pm.setFile("file.txt");
        assertEquals("file.txt", pm.getFile());

        pm.setFile(null);
        assertNull(pm.getFile());
    }

    @Test
    public void testResourceGetterSetter() {
        PropertyModel pm = new PropertyModel();
        pm.setResource("classpath:res");
        assertEquals("classpath:res", pm.getResource());

        pm.setResource("");
        assertEquals("", pm.getResource());

        pm.setResource(null);
        assertNull(pm.getResource());
    }

    /* --------------------------------------------------------------
       equals(Object) – contract and edge cases
       -------------------------------------------------------------- */
    @Test
    public void testEqualsReflexive() {
        PropertyModel pm = createPopulatedModel();
        assertTrue(pm.equals(pm));
    }

    @Test
    public void testEqualsNull() {
        PropertyModel pm = createPopulatedModel();
        assertFalse(pm.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        PropertyModel pm = createPopulatedModel();
        assertFalse(pm.equals("a string"));
    }

    @Test
    public void testEqualsSymmetricAndTransitive() {
        PropertyModel a = createPopulatedModel();
        PropertyModel b = createPopulatedModel();
        PropertyModel c = createPopulatedModel();

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsWhenFieldsDiffer() {
        PropertyModel base = createPopulatedModel();

        // value differs
        PropertyModel diffValue = createPopulatedModel();
        diffValue.setValue("different");
        assertFalse(base.equals(diffValue));

        // scopeStr differs
        PropertyModel diffScope = createPopulatedModel();
        diffScope.setScopeStr("different");
        assertFalse(base.equals(diffScope));

        // file differs
        PropertyModel diffFile = createPopulatedModel();
        diffFile.setFile("other.xml");
        assertFalse(base.equals(diffFile));

        // resource differs
        PropertyModel diffRes = createPopulatedModel();
        diffRes.setResource("classpath:other");
        assertFalse(base.equals(diffRes));

        // name differs (inherited)
        PropertyModel diffName = createPopulatedModel();
        diffName.setName("otherName");
        assertFalse(base.equals(diffName));
    }

    @Test
    public void testEqualsWithNullFields() {
        PropertyModel a = new PropertyModel();
        a.setName(null);
        a.setValue(null);
        a.setScopeStr(null);
        a.setFile(null);
        a.setResource(null);

        PropertyModel b = new PropertyModel(); // also all null
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
    }

    /* --------------------------------------------------------------
       hashCode() – consistency with equals
       -------------------------------------------------------------- */
    @Test
    public void testHashCodeConsistency() {
        PropertyModel a = createPopulatedModel();
        PropertyModel b = createPopulatedModel();

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // after mutation the hash codes should diverge (most likely)
        b.setValue("changed");
        assertNotEquals(a, b);
        // not a strict requirement, but we check that hashCode changes
        assertThat(b.hashCode(), not(equalTo(a.hashCode())));
    }

    @Test
    public void testHashCodeWithNullFields() {
        PropertyModel a = new PropertyModel(); // all null
        PropertyModel b = new PropertyModel(); // all null

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        a.setName("name");
        assertNotEquals(a, b);
        // hashCode should now differ
        assertThat(a.hashCode(), not(equalTo(b.hashCode())));
    }
}
