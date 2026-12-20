package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class PropertyModelTest {

    /** Helper to create a fully populated PropertyModel */
    private PropertyModel createPopulatedModel() {
        PropertyModel pm = new PropertyModel();
        pm.setName("myProperty");
        pm.setValue("someValue");
        pm.setScopeStr("context");
        pm.setFile("config.xml");
        pm.setResource("myResource");
        pm.setTag("tag");
        pm.setLineNumber(42);
        return pm;
    }

    @Test
    public void testGettersAndSetters() {
        PropertyModel pm = new PropertyModel();

        // default values are null
        assertNull(pm.getName());
        assertNull(pm.getValue());
        assertNull(pm.getScopeStr());
        assertNull(pm.getFile());
        assertNull(pm.getResource());

        // set values
        pm.setName("testName");
        pm.setValue("testValue");
        pm.setScopeStr("testScope");
        pm.setFile("testFile");
        pm.setResource("testResource");

        // verify getters return the same values
        assertEquals("testName", pm.getName());
        assertEquals("testValue", pm.getValue());
        assertEquals("testScope", pm.getScopeStr());
        assertEquals("testFile", pm.getFile());
        assertEquals("testResource", pm.getResource());
    }

    @Test
    public void testMakeNewInstanceCreatesEmptyModel() {
        PropertyModel original = createPopulatedModel();
        PropertyModel newInstance = original.makeNewInstance();

        // new instance should be a PropertyModel with all fields null / default
        assertNotSame(original, newInstance);
        assertTrue(newInstance instanceof PropertyModel);
        assertNull(newInstance.getName());
        assertNull(newInstance.getValue());
        assertNull(newInstance.getScopeStr());
        assertNull(newInstance.getFile());
        assertNull(newInstance.getResource());
        assertNull(newInstance.getTag());
        assertEquals(0, newInstance.getLineNumber());
    }

    @Test
    public void testMirrorCopiesAllFields() {
        PropertyModel source = createPopulatedModel();
        PropertyModel target = new PropertyModel(); // empty target

        // invoke protected mirror (accessible because test is in same package)
        target.mirror(source);

        // All fields should now match the source
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getValue(), target.getValue());
        assertEquals(source.getScopeStr(), target.getScopeStr());
        assertEquals(source.getFile(), target.getFile());
        assertEquals(source.getResource(), target.getResource());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
    }

    @Test
    public void testDuplicateCreatesEqualCopy() {
        PropertyModel original = createPopulatedModel();

        // Model.duplicate is a static utility that should use makeNewInstance + mirror
        Model copy = Model.duplicate(original);

        // The copy should be a PropertyModel and equal to the original
        assertTrue(copy instanceof PropertyModel);
        PropertyModel copyPm = (PropertyModel) copy;
        assertEquals(original, copyPm);
        // Ensure they are not the same instance
        assertNotSame(original, copyPm);
    }

    @Test
    public void testEqualsReflexiveAndNullAndDifferentClass() {
        PropertyModel pm = createPopulatedModel();

        // reflexive
        assertTrue(pm.equals(pm));

        // null comparison
        assertFalse(pm.equals(null));

        // different class
        assertFalse(pm.equals("some string"));
    }

    @Test
    public void testEqualsAndHashCodeWithIdenticalContent() {
        PropertyModel a = createPopulatedModel();
        PropertyModel b = createPopulatedModel();

        // They should be equal and have same hash code
        assertEquals(a, b);
        assertEquals(b, a);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsDetectsDifferencesInEachField() {
        PropertyModel base = createPopulatedModel();

        // Vary each field one by one and ensure inequality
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

        PropertyModel diffTag = createPopulatedModel();
        diffTag.setTag("differentTag");
        assertNotEquals(base, diffTag);

        PropertyModel diffLine = createPopulatedModel();
        diffLine.setLineNumber(999);
        assertNotEquals(base, diffLine);
    }

    @Test
    public void testHashCodeConsistencyAfterMutation() {
        PropertyModel pm = new PropertyModel();
        int initialHash = pm.hashCode();

        // Mutate fields
        pm.setName("name");
        pm.setValue("value");
        pm.setScopeStr("scope");
        pm.setFile("file");
        pm.setResource("resource");
        pm.setTag("tag");
        pm.setLineNumber(1);

        // Hash code should change after mutation (not guaranteed to be different,
        // but should remain consistent for the same state)
        int afterMutationHash = pm.hashCode();
        assertEquals(pm.hashCode(), afterMutationHash);
        // It's highly unlikely the hash stays identical to the initial all‑null hash,
        // but we guard against false positives by ensuring at least one field contributes.
        assertNotEquals(initialHash, afterMutationHash);
    }

    @Test
    public void testEqualsWithNullFields() {
        PropertyModel a = new PropertyModel();
        PropertyModel b = new PropertyModel();

        // Both have all fields null -> should be equal
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());

        // Set a single field on one instance
        a.setValue("value");
        assertNotEquals(a, b);

        // Mirror b from a, now they should be equal again
        b.mirror(a);
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testToStringDoesNotThrow() {
        PropertyModel pm = createPopulatedModel();
        // toString is inherited from Model; we just ensure it returns a non‑null string
        assertNotNull(pm.toString());
    }
}
