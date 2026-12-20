package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertyModelTest {

    /** Helper to create a fully populated PropertyModel */
    private PropertyModel createPopulatedModel() {
        PropertyModel pm = new PropertyModel();
        pm.setName("testName");
        pm.setValue("someValue");
        pm.setScopeStr("local");
        pm.setFile("config.xml");
        pm.setResource("resource.txt");
        pm.setTag("tag1");
        pm.setLineNumber(42);
        return pm;
    }

    @Test
    public void testGettersAndSetters() {
        PropertyModel pm = new PropertyModel();

        // initially all fields are null
        assertNull(pm.getName());
        assertNull(pm.getValue());
        assertNull(pm.getScopeStr());
        assertNull(pm.getFile());
        assertNull(pm.getResource());
        assertNull(pm.getTag());

        // set values
        pm.setName("myName");
        pm.setValue("myValue");
        pm.setScopeStr("myScope");
        pm.setFile("myFile");
        pm.setResource("myResource");
        pm.setTag("myTag");
        pm.setLineNumber(10);

        // verify getters
        assertEquals("myName", pm.getName());
        assertEquals("myValue", pm.getValue());
        assertEquals("myScope", pm.getScopeStr());
        assertEquals("myFile", pm.getFile());
        assertEquals("myResource", pm.getResource());
        assertEquals("myTag", pm.getTag());
        assertEquals(10, pm.getLineNumber());
    }

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        PropertyModel original = createPopulatedModel();
        PropertyModel fresh = original.makeNewInstance();

        // fresh instance should be a PropertyModel with all fields null/default
        assertNotSame(original, fresh);
        assertTrue(fresh instanceof PropertyModel);
        assertNull(fresh.getName());
        assertNull(fresh.getValue());
        assertNull(fresh.getScopeStr());
        assertNull(fresh.getFile());
        assertNull(fresh.getResource());
        assertNull(fresh.getTag());
        assertEquals(0, fresh.getLineNumber());
    }

    @Test
    public void testMirrorCopiesAllFieldsIncludingSuperFields() {
        PropertyModel source = createPopulatedModel();
        PropertyModel target = new PropertyModel(); // empty target

        // perform mirroring
        target.mirror(source);

        // verify that all fields have been copied
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getValue(), target.getValue());
        assertEquals(source.getScopeStr(), target.getScopeStr());
        assertEquals(source.getFile(), target.getFile());
        assertEquals(source.getResource(), target.getResource());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());

        // ensure that the two objects are equal after mirroring
        assertTrue(target.equals(source));
        assertTrue(source.equals(target));
    }

    @Test
    public void testEqualsAndHashCodeConsistency() {
        PropertyModel a = createPopulatedModel();
        PropertyModel b = createPopulatedModel(); // identical copy
        PropertyModel c = createPopulatedModel(); // will be altered

        // a and b should be equal and have same hash code
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // change one field in c and verify inequality
        c.setFile("differentFile.xml");
        assertFalse(a.equals(c));
        assertFalse(c.equals(a));

        // equality must be false when compared with null or different class
        assertFalse(a.equals(null));
        assertFalse(a.equals("some string"));

        // reflexivity
        assertTrue(a.equals(a));

        // transitivity: a == b && b == d => a == d
        PropertyModel d = createPopulatedModel();
        assertTrue(a.equals(b));
        assertTrue(b.equals(d));
        assertTrue(a.equals(d));
        assertEquals(a.hashCode(), d.hashCode());
    }

    @Test
    public void testEqualsWithNullFields() {
        PropertyModel p1 = new PropertyModel();
        PropertyModel p2 = new PropertyModel();

        // both have all fields null, should be equal
        assertTrue(p1.equals(p2));
        assertEquals(p1.hashCode(), p2.hashCode());

        // set only one field in p1
        p1.setValue("val");
        assertFalse(p1.equals(p2));

        // set same field in p2
        p2.setValue("val");
        assertTrue(p1.equals(p2));
        assertEquals(p1.hashCode(), p2.hashCode());
    }

    @Test
    public void testHashCodeChangesWhenFieldsChange() {
        PropertyModel pm = new PropertyModel();
        int initialHash = pm.hashCode();

        pm.setValue("v1");
        int hashAfterValue = pm.hashCode();
        assertNotEquals(initialHash, hashAfterValue);

        pm.setScopeStr("s1");
        int hashAfterScope = pm.hashCode();
        assertNotEquals(hashAfterValue, hashAfterScope);

        pm.setFile("f1");
        int hashAfterFile = pm.hashCode();
        assertNotEquals(hashAfterScope, hashAfterFile);

        pm.setResource("r1");
        int hashAfterResource = pm.hashCode();
        assertNotEquals(hashAfterFile, hashAfterResource);
    }
}
