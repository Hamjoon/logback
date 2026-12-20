package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertyModelTest {

    /** Helper subclass to expose protected methods for testing. */
    private static class TestablePropertyModel extends PropertyModel {
        @Override
        public PropertyModel makeNewInstance() {
            return super.makeNewInstance();
        }

        public void invokeMirror(Model that) {
            super.mirror(that);
        }
    }

    @Test
    public void testGettersAndSetters_DefaultValues() {
        PropertyModel pm = new PropertyModel();

        // defaults should be null
        assertNull(pm.getValue());
        assertNull(pm.getScopeStr());
        assertNull(pm.getFile());
        assertNull(pm.getResource());

        // set values
        pm.setValue("val");
        pm.setScopeStr("scope");
        pm.setFile("myFile.xml");
        pm.setResource("myResource");

        // verify getters return what was set
        assertEquals("val", pm.getValue());
        assertEquals("scope", pm.getScopeStr());
        assertEquals("myFile.xml", pm.getFile());
        assertEquals("myResource", pm.getResource());
    }

    @Test
    public void testMakeNewInstance_CreatesFreshObject() {
        TestablePropertyModel original = new TestablePropertyModel();
        original.setName("original");
        original.setValue("v");
        original.setScopeStr("s");
        original.setFile("f");
        original.setResource("r");

        PropertyModel copy = original.makeNewInstance();

        // must be a distinct instance
        assertNotSame(original, copy);
        // all fields should be null (default state)
        assertNull(copy.getName());
        assertNull(copy.getValue());
        assertNull(copy.getScopeStr());
        assertNull(copy.getFile());
        assertNull(copy.getResource());
    }

    @Test
    public void testMirror_CopiesAllFields() {
        TestablePropertyModel source = new TestablePropertyModel();
        source.setName("source");
        source.setValue("value");
        source.setScopeStr("scope");
        source.setFile("file.xml");
        source.setResource("resource");

        TestablePropertyModel target = new TestablePropertyModel();
        target.setName("different"); // should be overwritten by mirror
        target.setValue("old");
        target.setScopeStr("oldScope");
        target.setFile("oldFile");
        target.setResource("oldRes");

        target.invokeMirror(source);

        // all fields must now match source
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getValue(), target.getValue());
        assertEquals(source.getScopeStr(), target.getScopeStr());
        assertEquals(source.getFile(), target.getFile());
        assertEquals(source.getResource(), target.getResource());
    }

    @Test
    public void testEqualsAndHashCode_SymmetricAndConsistent() {
        PropertyModel a = new PropertyModel();
        a.setName("name");
        a.setValue("val");
        a.setScopeStr("sc");
        a.setFile("f.xml");
        a.setResource("res");

        PropertyModel b = new PropertyModel();
        b.setName("name");
        b.setValue("val");
        b.setScopeStr("sc");
        b.setFile("f.xml");
        b.setResource("res");

        // reflexive
        assertTrue(a.equals(a));

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive (clone b into c)
        PropertyModel c = new PropertyModel();
        c.setName("name");
        c.setValue("val");
        c.setScopeStr("sc");
        c.setFile("f.xml");
        c.setResource("res");
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // hashCode contract
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(b.hashCode(), c.hashCode());

        // inequality when any field differs
        PropertyModel altered = new PropertyModel();
        altered.setName("name");
        altered.setValue("different");
        altered.setScopeStr("sc");
        altered.setFile("f.xml");
        altered.setResource("res");
        assertFalse(a.equals(altered));
        assertNotEquals(a.hashCode(), altered.hashCode());
    }

    @Test
    public void testEquals_WithNullAndDifferentClass() {
        PropertyModel pm = new PropertyModel();
        pm.setName("n");
        pm.setValue("v");

        // compare with null
        assertFalse(pm.equals(null));

        // compare with different class
        assertFalse(pm.equals("some string"));
    }

    @Test
    public void testDuplicateViaModelUtility() {
        PropertyModel original = new PropertyModel();
        original.setName("orig");
        original.setValue("val");
        original.setScopeStr("scope");
        original.setFile("file.txt");
        original.setResource("resource");

        // Model.duplicate should create a deep copy using mirror internally
        Model duplicated = Model.duplicate(original);
        assertTrue(duplicated instanceof PropertyModel);
        PropertyModel copy = (PropertyModel) duplicated;

        // verify equality but distinct instances
        assertEquals(original, copy);
        assertNotSame(original, copy);

        // Mutate copy and ensure original stays unchanged
        copy.setValue("newVal");
        assertNotEquals(original.getValue(), copy.getValue());
        assertEquals("val", original.getValue());
    }

    @Test
    public void testHashCode_ChangesWhenFieldsChange() {
        PropertyModel pm = new PropertyModel();
        int hashBefore = pm.hashCode();

        pm.setValue("v");
        assertNotEquals(hashBefore, pm.hashCode());

        int hashAfterValue = pm.hashCode();
        pm.setScopeStr("s");
        assertNotEquals(hashAfterValue, pm.hashCode());
    }

    @Test
    public void testSettersAllowNullValues() {
        PropertyModel pm = new PropertyModel();
        pm.setValue(null);
        pm.setScopeStr(null);
        pm.setFile(null);
        pm.setResource(null);
        pm.setName(null);

        assertNull(pm.getValue());
        assertNull(pm.getScopeStr());
        assertNull(pm.getFile());
        assertNull(pm.getResource());
        assertNull(pm.getName());
    }
}
