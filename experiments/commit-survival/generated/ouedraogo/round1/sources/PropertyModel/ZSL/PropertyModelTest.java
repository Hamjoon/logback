package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import ch.qos.logback.core.model.NamedModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit4 test suite for {@link PropertyModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter/Setter contracts for all properties.</li>
 *   <li>Object equality and hash‑code consistency.</li>
 *   <li>Behaviour of the protected {@code makeNewInstance} factory method.</li>
 *   <li>Behaviour of the protected {@code mirror} method.</li>
 *   <li>Interaction with the {@link NamedModel} superclass (name handling).</li>
 * </ul>
 *
 * The test class lives in the same package as {@link PropertyModel} so that
 * protected members can be accessed directly.
 */
public class PropertyModelTest {

    /** Helper to create a fully populated PropertyModel instance. */
    private PropertyModel createPopulatedModel() {
        PropertyModel pm = new PropertyModel();
        pm.setName("myProp");          // from NamedModel
        pm.setTag("myTag");            // from Model
        pm.setLineNumber(42);          // from Model
        pm.setValue("someValue");
        pm.setScopeStr("local");
        pm.setFile("myFile.txt");
        pm.setResource("myResource");
        return pm;
    }

    @Test
    public void testDefaultState() {
        PropertyModel pm = new PropertyModel();
        // All fields defined in PropertyModel should be null initially
        assertNull(pm.getValue());
        assertNull(pm.getScopeStr());
        assertNull(pm.getFile());
        assertNull(pm.getResource());

        // Inherited fields from Model/NamedModel have their own defaults (null / 0)
        assertNull(pm.getName());
        assertNull(pm.getTag());
        assertEquals(0, pm.getLineNumber());
    }

    @Test
    public void testGettersAndSetters() {
        PropertyModel pm = new PropertyModel();

        pm.setValue("val");
        assertEquals("val", pm.getValue());

        pm.setScopeStr("scope");
        assertEquals("scope", pm.getScopeStr());

        pm.setFile("file.txt");
        assertEquals("file.txt", pm.getFile());

        pm.setResource("resource.xml");
        assertEquals("resource.xml", pm.getResource());

        // Verify that setters do not interfere with each other
        pm.setValue(null);
        assertNull(pm.getValue());
        assertEquals("scope", pm.getScopeStr());
        assertEquals("file.txt", pm.getFile());
        assertEquals("resource.xml", pm.getResource());
    }

    @Test
    public void testEqualsReflexiveSymmetricAndNull() {
        PropertyModel a = createPopulatedModel();

        // Reflexive
        assertTrue(a.equals(a));

        // Null comparison
        assertFalse(a.equals(null));

        // Different class
        Model genericModel = new Model();
        assertFalse(a.equals(genericModel));
    }

    @Test
    public void testEqualsAndHashCodeWithSameValues() {
        PropertyModel a = createPopulatedModel();
        PropertyModel b = createPopulatedModel();

        // They should be equal because all fields (including inherited ones) match
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Hash codes must be identical for equal objects
        assertEquals(a.hashCode(), b.hashCode());
    }

    @Test
    public void testEqualsDetectsDifferencesInEachField() {
        PropertyModel base = createPopulatedModel();

        // Helper to clone and then modify a single field
        java.util.function.BiConsumer<PropertyModel, Object> modifier = (pm, newValue) -> {
            // No-op placeholder; actual modifications are done below per field
        };

        // Different name (superclass field)
        PropertyModel diffName = createPopulatedModel();
        diffName.setName("differentName");
        assertFalse(base.equals(diffName));

        // Different tag (Model field)
        PropertyModel diffTag = createPopulatedModel();
        diffTag.setTag("differentTag");
        assertFalse(base.equals(diffTag));

        // Different line number
        PropertyModel diffLine = createPopulatedModel();
        diffLine.setLineNumber(99);
        assertFalse(base.equals(diffLine));

        // Different value
        PropertyModel diffValue = createPopulatedModel();
        diffValue.setValue("otherValue");
        assertFalse(base.equals(diffValue));

        // Different scopeStr
        PropertyModel diffScope = createPopulatedModel();
        diffScope.setScopeStr("otherScope");
        assertFalse(base.equals(diffScope));

        // Different file
        PropertyModel diffFile = createPopulatedModel();
        diffFile.setFile("otherFile.txt");
        assertFalse(base.equals(diffFile));

        // Different resource
        PropertyModel diffRes = createPopulatedModel();
        diffRes.setResource("otherResource");
        assertFalse(base.equals(diffRes));
    }

    @Test
    public void testHashCodeConsistencyWithMutations() {
        PropertyModel pm = createPopulatedModel();
        int originalHash = pm.hashCode();

        // Change a field – hash code should change (not required by contract but highly likely)
        pm.setValue("changed");
        int newHash = pm.hashCode();
        assertNotEquals("Hash code should reflect state change", originalHash, newHash);
    }

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        PropertyModel original = createPopulatedModel();

        // makeNewInstance is protected; we can invoke it directly because the test class
        // resides in the same package.
        PropertyModel fresh = original.makeNewInstance();

        assertNotSame("makeNewInstance must return a new instance", original, fresh);
        assertNull("New instance should have null value field", fresh.getValue());
        assertNull("New instance should have null scopeStr field", fresh.getScopeStr());
        assertNull("New instance should have null file field", fresh.getFile());
        assertNull("New instance should have null resource field", fresh.getResource());

        // Superclass fields should also be at their defaults
        assertNull(fresh.getName());
        assertNull(fresh.getTag());
        assertEquals(0, fresh.getLineNumber());
    }

    @Test
    public void testMirrorCopiesAllRelevantState() {
        PropertyModel source = createPopulatedModel();
        PropertyModel target = new PropertyModel(); // empty target

        // Mirror the source into target
        target.mirror(source);

        // Verify that all PropertyModel specific fields are copied
        assertEquals(source.getValue(), target.getValue());
        assertEquals(source.getScopeStr(), target.getScopeStr());
        assertEquals(source.getFile(), target.getFile());
        assertEquals(source.getResource(), target.getResource());

        // Verify that inherited fields are also mirrored (NamedModel & Model)
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());
    }

    @Test
    public void testEqualsIsTransitive() {
        PropertyModel a = createPopulatedModel();
        PropertyModel b = createPopulatedModel();
        PropertyModel c = createPopulatedModel();

        // a == b, b == c => a == c
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsWithSubclassOfModelIsFalse() {
        // Create an anonymous subclass of Model (allowed because Model is concrete)
        Model subclass = new Model() {
            // No additional state
        };
        PropertyModel pm = createPopulatedModel();

        // Even if we manually set the same fields via reflection (not needed), the class check
        // in PropertyModel.equals should reject it.
        assertFalse(pm.equals(subclass));
    }

    @Test
    public void testToStringDoesNotThrow() {
        PropertyModel pm = createPopulatedModel();
        // The toString implementation is inherited from Model; we only assert that it returns
        // a non‑null string and does not throw.
        String s = pm.toString();
        assertNotNull(s);
        // Basic sanity check: the string should contain the class name
        assertThat(s, Matchers.containsString(PropertyModel.class.getSimpleName()));
    }
}
