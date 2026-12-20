package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertyModelTest {

    /** Helper to create a fully populated PropertyModel */
    private PropertyModel createPopulatedModel() {
        PropertyModel pm = new PropertyModel();
        pm.setName("myName");
        pm.setValue("someValue");
        pm.setScopeStr("local");
        pm.setFile("config.xml");
        pm.setResource("classpath:resource");
        return pm;
    }

    @Test
    public void testMakeNewInstanceCreatesEmptyObject() {
        PropertyModel prototype = new PropertyModel();
        PropertyModel fresh = prototype.makeNewInstance();

        assertNotNull("makeNewInstance should never return null", fresh);
        assertTrue("Returned instance must be a PropertyModel", fresh instanceof PropertyModel);

        // All fields should be null (including inherited name)
        assertNull("Name should be null", fresh.getName());
        assertNull("Value should be null", fresh.getValue());
        assertNull("ScopeStr should be null", fresh.getScopeStr());
        assertNull("File should be null", fresh.getFile());
        assertNull("Resource should be null", fresh.getResource());
    }

    @Test
    public void testMirrorCopiesAllFieldsIncludingSuperclass() {
        PropertyModel source = createPopulatedModel();
        PropertyModel target = new PropertyModel(); // empty target

        // Ensure target is initially different
        assertNotEquals(source, target);

        // Perform mirror
        target.mirror(source);

        // Verify that all fields (including name from NamedModel) are copied
        assertEquals("Name should be mirrored", source.getName(), target.getName());
        assertEquals("Value should be mirrored", source.getValue(), target.getValue());
        assertEquals("ScopeStr should be mirrored", source.getScopeStr(), target.getScopeStr());
        assertEquals("File should be mirrored", source.getFile(), target.getFile());
        assertEquals("Resource should be mirrored", source.getResource(), target.getResource());

        // After mirroring, objects should be equal
        assertEquals("Objects should be equal after mirroring", source, target);
    }

    @Test(expected = NullPointerException.class)
    public void testMirrorWithNullThrowsNPE() {
        PropertyModel target = new PropertyModel();
        // This should throw a NullPointerException because the method tries to cast null
        target.mirror(null);
    }

    @Test(expected = ClassCastException.class)
    public void testMirrorWithWrongModelTypeThrowsClassCastException() {
        PropertyModel target = new PropertyModel();
        // Use a plain Model instance (cannot be cast to PropertyModel inside mirror)
        Model wrong = new Model();
        target.mirror(wrong);
    }

    @Test
    public void testGettersAndSettersWorkCorrectly() {
        PropertyModel pm = new PropertyModel();

        pm.setName("testName");
        assertEquals("testName", pm.getName());

        pm.setValue("val");
        assertEquals("val", pm.getValue());

        pm.setScopeStr("scope");
        assertEquals("scope", pm.getScopeStr());

        pm.setFile("file.txt");
        assertEquals("file.txt", pm.getFile());

        pm.setResource("resourcePath");
        assertEquals("resourcePath", pm.getResource());
    }

    @Test
    public void testEqualsReflexiveSymmetricTransitive() {
        PropertyModel a = createPopulatedModel();
        PropertyModel b = createPopulatedModel();
        PropertyModel c = createPopulatedModel();

        // Reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // Symmetric
        assertTrue("a.equals(b) should be true", a.equals(b));
        assertTrue("b.equals(a) should be true", b.equals(a));

        // Transitive
        assertTrue("b.equals(c) should be true", b.equals(c));
        assertTrue("a.equals(c) should be true (transitivity)", a.equals(c));
    }

    @Test
    public void testEqualsWithNullAndDifferentClass() {
        PropertyModel a = createPopulatedModel();

        assertFalse("Object should not be equal to null", a.equals(null));
        assertFalse("Object should not be equal to an instance of another class", a.equals("some string"));
    }

    @Test
    public void testEqualsWithDifferentFieldValues() {
        PropertyModel base = createPopulatedModel();

        PropertyModel diffName = createPopulatedModel();
        diffName.setName("differentName");
        assertNotEquals(base, diffName);

        PropertyModel diffValue = createPopulatedModel();
        diffValue.setValue("differentValue");
        assertNotEquals(base, diffValue);

        PropertyModel diffScope = createPopulatedModel();
        diffScope.setScopeStr("differentScope");
        assertNotEquals(base, diffScope);

        PropertyModel diffFile = createPopulatedModel();
        diffFile.setFile("differentFile");
        assertNotEquals(base, diffFile);

        PropertyModel diffResource = createPopulatedModel();
        diffResource.setResource("differentResource");
        assertNotEquals(base, diffResource);
    }

    @Test
    public void testEqualsWhenAllFieldsAreNull() {
        PropertyModel a = new PropertyModel(); // all fields null, name also null
        PropertyModel b = new PropertyModel();

        assertEquals("Two empty PropertyModels should be equal", a, b);
        assertEquals("HashCodes must match for equal objects", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        PropertyModel a = createPopulatedModel();
        PropertyModel b = createPopulatedModel();

        assertEquals("Objects that are equal must have same hashCode", a.hashCode(), b.hashCode());

        // Change a field and verify hashCodes diverge
        a.setFile("changedFile");
        assertNotEquals("Objects with different state should have different hashCodes", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCodeDoesNotChangeWhenFieldsUnchanged() {
        PropertyModel pm = createPopulatedModel();
        int originalHash = pm.hashCode();

        // Repeated calls without mutation should return same hash
        assertEquals("Hash code should be stable", originalHash, pm.hashCode());
        assertEquals("Hash code should be stable", originalHash, pm.hashCode());
    }

    @Test
    public void testEqualsHandlesEmptyStringsAndNullsProperly() {
        PropertyModel a = new PropertyModel();
        a.setName("");
        a.setValue("");
        a.setScopeStr("");
        a.setFile("");
        a.setResource("");

        PropertyModel b = new PropertyModel();
        b.setName("");
        b.setValue("");
        b.setScopeStr("");
        b.setFile("");
        b.setResource("");

        assertEquals("Objects with empty strings should be equal", a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Now set one field to null and verify inequality
        a.setFile(null);
        assertNotEquals("Objects should differ when one field is null", a, b);
    }

    @Test
    public void testToStringDoesNotThrowAndContainsClassName() {
        PropertyModel pm = createPopulatedModel();
        String str = pm.toString();

        assertNotNull("toString should never return null", str);
        assertThat("toString should contain class name", str, containsString(PropertyModel.class.getSimpleName()));
    }
}
