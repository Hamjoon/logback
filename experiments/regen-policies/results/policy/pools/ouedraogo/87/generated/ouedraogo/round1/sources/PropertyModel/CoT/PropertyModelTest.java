package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertyModelTest {

    /* ----------------------------------------------------------------------
     * List of public methods (including inherited public methods that are
     * overridden) in PropertyModel:
     * ----------------------------------------------------------------------
     * public String getValue()
     * public void setValue(String value)
     * public String getScopeStr()
     * public void setScopeStr(String scopeStr)
     * public String getFile()
     * public void setFile(String file)
     * public String getResource()
     * public void setResource(String resource)
     * public int hashCode()
     * public boolean equals(Object obj)
     *
     * Protected methods (accessible because the test resides in the same
     * package):
     * protected PropertyModel makeNewInstance()
     * protected void mirror(Model that)
     * ---------------------------------------------------------------------- */

    /* ----------------------------------------------------------------------
     * Basic getter / setter tests
     * ---------------------------------------------------------------------- */
    @Test
    public void testValueGetterSetter() {
        PropertyModel pm = new PropertyModel();
        assertNull(pm.getValue());

        pm.setValue("myValue");
        assertEquals("myValue", pm.getValue());

        pm.setValue(null);
        assertNull(pm.getValue());
    }

    @Test
    public void testScopeStrGetterSetter() {
        PropertyModel pm = new PropertyModel();
        assertNull(pm.getScopeStr());

        pm.setScopeStr("local");
        assertEquals("local", pm.getScopeStr());

        pm.setScopeStr(null);
        assertNull(pm.getScopeStr());
    }

    @Test
    public void testFileGetterSetter() {
        PropertyModel pm = new PropertyModel();
        assertNull(pm.getFile());

        pm.setFile("config.xml");
        assertEquals("config.xml", pm.getFile());

        pm.setFile(null);
        assertNull(pm.getFile());
    }

    @Test
    public void testResourceGetterSetter() {
        PropertyModel pm = new PropertyModel();
        assertNull(pm.getResource());

        pm.setResource("classpath:my.properties");
        assertEquals("classpath:my.properties", pm.getResource());

        pm.setResource(null);
        assertNull(pm.getResource());
    }

    /* ----------------------------------------------------------------------
     * Tests for makeNewInstance (protected)
     * ---------------------------------------------------------------------- */
    @Test
    public void testMakeNewInstanceCreatesEmptyInstance() {
        PropertyModel original = new PropertyModel();
        original.setValue("v");
        original.setScopeStr("s");
        original.setFile("f");
        original.setResource("r");

        PropertyModel newInstance = original.makeNewInstance();

        // New instance should be of the same type but all fields default to null
        assertNotSame(original, newInstance);
        assertTrue(newInstance instanceof PropertyModel);
        assertNull(newInstance.getValue());
        assertNull(newInstance.getScopeStr());
        assertNull(newInstance.getFile());
        assertNull(newInstance.getResource());
    }

    /* ----------------------------------------------------------------------
     * Tests for mirror (protected)
     * ---------------------------------------------------------------------- */
    @Test
    public void testMirrorCopiesAllFields() {
        PropertyModel source = new PropertyModel();
        source.setValue("value1");
        source.setScopeStr("scope1");
        source.setFile("file1");
        source.setResource("resource1");
        source.setName("name1"); // from NamedModel

        PropertyModel target = new PropertyModel();
        target.setValue("old");
        target.setScopeStr("oldScope");
        target.setFile("oldFile");
        target.setResource("oldResource");
        target.setName("oldName");

        // mirror is protected, but accessible because test is in same package
        target.mirror(source);

        // Verify that all fields (including those from super) are copied
        assertEquals("value1", target.getValue());
        assertEquals("scope1", target.getScopeStr());
        assertEquals("file1", target.getFile());
        assertEquals("resource1", target.getResource());
        assertEquals("name1", target.getName());
    }

    @Test(expected = ClassCastException.class)
    public void testMirrorWithWrongTypeThrowsException() {
        PropertyModel target = new PropertyModel();

        // Create a Model that is NOT a PropertyModel (NamedModel is abstract? actually concrete)
        NamedModel notProperty = new NamedModel(); // inherits from Model, not PropertyModel

        // This should throw ClassCastException because mirror casts to PropertyModel
        target.mirror(notProperty);
    }

    /* ----------------------------------------------------------------------
     * Equality and hashCode tests
     * ---------------------------------------------------------------------- */
    @Test
    public void testEqualsReflexive() {
        PropertyModel pm = new PropertyModel();
        pm.setName("n");
        pm.setValue("v");
        pm.setScopeStr("s");
        pm.setFile("f");
        pm.setResource("r");

        assertTrue(pm.equals(pm));
    }

    @Test
    public void testEqualsSymmetricAndConsistent() {
        PropertyModel a = new PropertyModel();
        a.setName("n");
        a.setValue("v");
        a.setScopeStr("s");
        a.setFile("f");
        a.setResource("r");

        PropertyModel b = new PropertyModel();
        b.setName("n");
        b.setValue("v");
        b.setScopeStr("s");
        b.setFile("f");
        b.setResource("r");

        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsWithNullAndDifferentClass() {
        PropertyModel pm = new PropertyModel();
        assertFalse(pm.equals(null));
        assertFalse(pm.equals("some string"));
    }

    @Test
    public void testEqualsWhenFieldsDiffer() {
        PropertyModel base = new PropertyModel();
        base.setName("n");
        base.setValue("v");
        base.setScopeStr("s");
        base.setFile("f");
        base.setResource("r");

        // Change each field one by one and verify inequality
        PropertyModel diff = new PropertyModel();
        diff.setName("n");
        diff.setValue("different");
        diff.setScopeStr("s");
        diff.setFile("f");
        diff.setResource("r");
        assertFalse(base.equals(diff));

        diff.setValue("v");
        diff.setScopeStr("differentScope");
        assertFalse(base.equals(diff));

        diff.setScopeStr("s");
        diff.setFile("differentFile");
        assertFalse(base.equals(diff));

        diff.setFile("f");
        diff.setResource("differentResource");
        assertFalse(base.equals(diff));

        diff.setResource("r");
        diff.setName("differentName");
        assertFalse(base.equals(diff));
    }

    @Test
    public void testHashCodeConsistencyWithNullFields() {
        PropertyModel a = new PropertyModel(); // all fields null
        PropertyModel b = new PropertyModel(); // all fields null

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());
    }

    /* ----------------------------------------------------------------------
     * Additional sanity checks using Hamcrest for readability
     * ---------------------------------------------------------------------- */
    @Test
    public void testHamcrestMatchersOnEqualsAndHashCode() {
        PropertyModel p1 = new PropertyModel();
        p1.setName("n1");
        p1.setValue("v1");
        p1.setScopeStr("s1");
        p1.setFile("f1");
        p1.setResource("r1");

        PropertyModel p2 = new PropertyModel();
        p2.setName("n1");
        p2.setValue("v1");
        p2.setScopeStr("s1");
        p2.setFile("f1");
        p2.setResource("r1");

        assertThat(p1, is(equalTo(p2)));
        assertThat(p1.hashCode(), is(p2.hashCode()));
    }
}
