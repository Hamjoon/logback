package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class PropertyModelTest {

    /** 
     * Helper subclass to expose the protected {@code makeNewInstance} and {@code mirror}
     * methods for testing.
     */
    private static class TestablePropertyModel extends PropertyModel {
        @Override
        public PropertyModel makeNewInstance() {
            // expose as public for test
            return super.makeNewInstance();
        }

        public void callMirror(PropertyModel other) {
            super.mirror(other);
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Basic getter / setter tests                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSetValue() {
        PropertyModel pm = new PropertyModel();
        assertNull(pm.getValue());

        pm.setValue("someValue");
        assertEquals("someValue", pm.getValue());

        // edge case: null assignment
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

        pm.setResource("classpath:myresource");
        assertEquals("classpath:myresource", pm.getResource());

        pm.setResource("");
        assertEquals("", pm.getResource());

        pm.setResource(null);
        assertNull(pm.getResource());
    }

    /* --------------------------------------------------------------------- */
    /*  makeNewInstance (protected)                                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesEmptyInstance() {
        TestablePropertyModel pm = new TestablePropertyModel();
        pm.setName("original");
        pm.setValue("val");
        pm.setScopeStr("scope");
        pm.setFile("file.txt");
        pm.setResource("res");

        PropertyModel newInst = pm.makeNewInstance();
        assertNotSame(pm, newInst);
        assertTrue(newInst instanceof PropertyModel);

        // All fields should be null / default in the fresh instance
        assertNull(newInst.getName());
        assertNull(newInst.getValue());
        assertNull(newInst.getScopeStr());
        assertNull(newInst.getFile());
        assertNull(newInst.getResource());
    }

    /* --------------------------------------------------------------------- */
    /*  mirror (protected)                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMirrorCopiesAllFields() {
        TestablePropertyModel source = new TestablePropertyModel();
        source.setName("srcName");
        source.setValue("srcValue");
        source.setScopeStr("srcScope");
        source.setFile("srcFile");
        source.setResource("srcRes");

        TestablePropertyModel target = new TestablePropertyModel();
        // ensure target starts with different values
        target.setName("tgtName");
        target.setValue("tgtValue");
        target.setScopeStr("tgtScope");
        target.setFile("tgtFile");
        target.setResource("tgtRes");

        // invoke protected mirror via helper
        target.callMirror(source);

        // fields from NamedModel (name) should also be mirrored via super.mirror
        assertEquals("srcName", target.getName());

        // PropertyModel specific fields
        assertEquals("srcValue", target.getValue());
        assertEquals("srcScope", target.getScopeStr());
        assertEquals("srcFile", target.getFile());
        assertEquals("srcRes", target.getResource());
    }

    @Test
    public void testMirrorWithNullFields() {
        TestablePropertyModel source = new TestablePropertyModel();
        source.setName(null);
        source.setValue(null);
        source.setScopeStr(null);
        source.setFile(null);
        source.setResource(null);

        TestablePropertyModel target = new TestablePropertyModel();
        target.setName("nonNull");
        target.setValue("nonNull");
        target.setScopeStr("nonNull");
        target.setFile("nonNull");
        target.setResource("nonNull");

        target.callMirror(source);

        assertNull(target.getName());
        assertNull(target.getValue());
        assertNull(target.getScopeStr());
        assertNull(target.getFile());
        assertNull(target.getResource());
    }

    /* --------------------------------------------------------------------- */
    /*  equals & hashCode                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEqualsReflexiveAndNullAndDifferentClass() {
        PropertyModel pm = new PropertyModel();
        pm.setName("test");
        pm.setValue("v");
        pm.setScopeStr("s");
        pm.setFile("f");
        pm.setResource("r");

        // reflexive
        assertTrue(pm.equals(pm));

        // null comparison
        assertFalse(pm.equals(null));

        // different class
        assertFalse(pm.equals("someString"));
    }

    @Test
    public void testEqualsSymmetricAndTransitive() {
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

        PropertyModel c = new PropertyModel();
        c.setName("n");
        c.setValue("v");
        c.setScopeStr("s");
        c.setFile("f");
        c.setResource("r");

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsWithDifferentFieldValues() {
        PropertyModel base = new PropertyModel();
        base.setName("name");
        base.setValue("value");
        base.setScopeStr("scope");
        base.setFile("file");
        base.setResource("resource");

        // change each field one by one and verify inequality
        PropertyModel diffName = new PropertyModel();
        diffName.setName("different");
        diffName.setValue("value");
        diffName.setScopeStr("scope");
        diffName.setFile("file");
        diffName.setResource("resource");
        assertFalse(base.equals(diffName));

        PropertyModel diffValue = new PropertyModel();
        diffValue.setName("name");
        diffValue.setValue("different");
        diffValue.setScopeStr("scope");
        diffValue.setFile("file");
        diffValue.setResource("resource");
        assertFalse(base.equals(diffValue));

        PropertyModel diffScope = new PropertyModel();
        diffScope.setName("name");
        diffScope.setValue("value");
        diffScope.setScopeStr("different");
        diffScope.setFile("file");
        diffScope.setResource("resource");
        assertFalse(base.equals(diffScope));

        PropertyModel diffFile = new PropertyModel();
        diffFile.setName("name");
        diffFile.setValue("value");
        diffFile.setScopeStr("scope");
        diffFile.setFile("different");
        diffFile.setResource("resource");
        assertFalse(base.equals(diffFile));

        PropertyModel diffResource = new PropertyModel();
        diffResource.setName("name");
        diffResource.setValue("value");
        diffResource.setScopeStr("scope");
        diffResource.setFile("file");
        diffResource.setResource("different");
        assertFalse(base.equals(diffResource));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        PropertyModel x = new PropertyModel();
        x.setName("x");
        x.setValue("val");
        x.setScopeStr("sc");
        x.setFile("f");
        x.setResource("r");

        PropertyModel y = new PropertyModel();
        y.setName("x");
        y.setValue("val");
        y.setScopeStr("sc");
        y.setFile("f");
        y.setResource("r");

        assertTrue(x.equals(y));
        assertEquals(x.hashCode(), y.hashCode());

        // modify one field -> hashCodes likely differ (not a contract requirement but good to check)
        y.setFile("differentFile");
        assertFalse(x.equals(y));
        // hash codes may differ; we just ensure they are not forced to be equal
        assertNotEquals(x.hashCode(), y.hashCode());
    }

    @Test
    public void testHashCodeWithNullFields() {
        PropertyModel a = new PropertyModel(); // all null
        PropertyModel b = new PropertyModel(); // all null

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        a.setValue("val");
        assertFalse(a.equals(b));
        // hash codes change when a field changes
        assertNotEquals(a.hashCode(), b.hashCode());
    }
}
