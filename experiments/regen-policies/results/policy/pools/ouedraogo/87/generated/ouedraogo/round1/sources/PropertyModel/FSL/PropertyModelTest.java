package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * Comprehensive JUnit‑4 test suite for {@link PropertyModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter behaviour for all mutable fields.</li>
 *   <li>Protected {@code makeNewInstance()} – creation of a fresh instance.</li>
 *   <li>{@code mirror(Model)} – deep copy of all properties including the
 *       {@link NamedModel} part (name, tag, lineNumber).</li>
 *   <li>{@code equals(Object)} – reflexivity, symmetry, transitivity,
 *       null handling, type checking and field‑wise comparison.</li>
 *   <li>{@code hashCode()} – consistency with {@code equals} and inclusion of
 *       all relevant fields.</li>
 * </ul>
 *
 * The test class resides in the same package as {@link PropertyModel},
 * therefore it can invoke protected members directly.
 */
public class PropertyModelTest {

    /** Helper to create a fully populated PropertyModel instance. */
    private PropertyModel createPopulatedModel() {
        PropertyModel pm = new PropertyModel();
        pm.setName("myProp");            // from NamedModel
        pm.setTag("tag");                // from Model
        pm.setLineNumber(42);            // from Model
        pm.setValue("someValue");
        pm.setScopeStr("context");
        pm.setFile("/tmp/config.xml");
        pm.setResource("classpath:myresource");
        return pm;
    }

    @Test
    public void testGettersAndSetters() {
        PropertyModel pm = new PropertyModel();

        // default values are null
        assertNull(pm.getValue());
        assertNull(pm.getScopeStr());
        assertNull(pm.getFile());
        assertNull(pm.getResource());

        // set and verify each property
        pm.setValue("val");
        assertEquals("val", pm.getValue());

        pm.setScopeStr("scope");
        assertEquals("scope", pm.getScopeStr());

        pm.setFile("file.txt");
        assertEquals("file.txt", pm.getFile());

        pm.setResource("res");
        assertEquals("res", pm.getResource());

        // also test NamedModel's name handling (inherited)
        pm.setName("propName");
        assertEquals("propName", pm.getName());
    }

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        PropertyModel original = createPopulatedModel();

        // makeNewInstance is protected – accessible because the test class is in the same package
        PropertyModel fresh = original.makeNewInstance();

        assertNotNull(fresh);
        assertNotSame(original, fresh);
        assertTrue(fresh instanceof PropertyModel);

        // a fresh instance must not carry over any state
        assertNull(fresh.getName());
        assertNull(fresh.getTag());
        assertEquals(0, fresh.getLineNumber()); // default int value
        assertNull(fresh.getValue());
        assertNull(fresh.getScopeStr());
        assertNull(fresh.getFile());
        assertNull(fresh.getResource());
    }

    @Test
    public void testMirrorCopiesAllFieldsIncludingSuperFields() {
        PropertyModel source = createPopulatedModel();

        PropertyModel target = new PropertyModel();
        // give target different initial state
        target.setName("different");
        target.setTag("otherTag");
        target.setLineNumber(99);
        target.setValue("oldValue");
        target.setScopeStr("oldScope");
        target.setFile("oldFile");
        target.setResource("oldResource");

        // perform the mirror operation
        target.mirror(source);

        // verify that every field now matches the source
        assertEquals(source.getName(), target.getName());
        assertEquals(source.getTag(), target.getTag());
        assertEquals(source.getLineNumber(), target.getLineNumber());

        assertEquals(source.getValue(), target.getValue());
        assertEquals(source.getScopeStr(), target.getScopeStr());
        assertEquals(source.getFile(), target.getFile());
        assertEquals(source.getResource(), target.getResource());
    }

    @Test
    public void testEqualsReflexiveAndNullAndDifferentClass() {
        PropertyModel pm = createPopulatedModel();

        // reflexive
        assertTrue(pm.equals(pm));

        // null
        assertFalse(pm.equals(null));

        // different class
        assertFalse(pm.equals("a string"));
    }

    @Test
    public void testEqualsSymmetricAndTransitive() {
        PropertyModel a = createPopulatedModel();
        PropertyModel b = createPopulatedModel();
        PropertyModel c = createPopulatedModel();

        // a == b
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitivity a == b && b == c => a == c
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));

        // hashCodes must also match
        assertEquals(a.hashCode(), b.hashCode());
        assertEquals(b.hashCode(), c.hashCode());
    }

    @Test
    public void testEqualsDetectsDifferencesInEachField() {
        PropertyModel base = createPopulatedModel();

        // Helper to clone the base and then modify a single field
        java.util.function.Function<java.util.function.Consumer<PropertyModel>, PropertyModel> cloneAndMutate =
                (mutator) -> {
                    PropertyModel clone = createPopulatedModel();
                    mutator.accept(clone);
                    return clone;
                };

        // Different name (super field)
        PropertyModel diffName = cloneAndMutate.apply(pm -> pm.setName("otherName"));
        assertFalse(base.equals(diffName));

        // Different tag (super field)
        PropertyModel diffTag = cloneAndMutate.apply(pm -> pm.setTag("otherTag"));
        assertFalse(base.equals(diffTag));

        // Different lineNumber (super field)
        PropertyModel diffLine = cloneAndMutate.apply(pm -> pm.setLineNumber(123));
        assertFalse(base.equals(diffLine));

        // Different value
        PropertyModel diffValue = cloneAndMutate.apply(pm -> pm.setValue("otherValue"));
        assertFalse(base.equals(diffValue));

        // Different scopeStr
        PropertyModel diffScope = cloneAndMutate.apply(pm -> pm.setScopeStr("otherScope"));
        assertFalse(base.equals(diffScope));

        // Different file
        PropertyModel diffFile = cloneAndMutate.apply(pm -> pm.setFile("otherFile"));
        assertFalse(base.equals(diffFile));

        // Different resource
        PropertyModel diffResource = cloneAndMutate.apply(pm -> pm.setResource("otherResource"));
        assertFalse(base.equals(diffResource));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        PropertyModel x = createPopulatedModel();
        PropertyModel y = createPopulatedModel();

        assertTrue(x.equals(y));
        assertEquals(x.hashCode(), y.hashCode());

        // change a field – equality breaks and hashCodes diverge
        y.setFile("changedFile");
        assertFalse(x.equals(y));
        // hashCodes are allowed to be equal by coincidence, but a difference is highly likely;
        // we assert they are not equal to catch obvious implementation errors.
        assertNotEquals(x.hashCode(), y.hashCode());
    }

    @Test
    public void testHashCodeUsesAllRelevantFields() {
        PropertyModel pm = createPopulatedModel();
        int originalHash = pm.hashCode();

        // Alter each field one by one and verify that the hash code changes.
        // This does not prove *every* field participates, but gives strong confidence.

        PropertyModel altered = createPopulatedModel();
        altered.setValue("different");
        assertNotEquals(originalHash, altered.hashCode());

        altered = createPopulatedModel();
        altered.setScopeStr("different");
        assertNotEquals(originalHash, altered.hashCode());

        altered = createPopulatedModel();
        altered.setFile("different");
        assertNotEquals(originalHash, altered.hashCode());

        altered = createPopulatedModel();
        altered.setResource("different");
        assertNotEquals(originalHash, altered.hashCode());

        // Super fields
        altered = createPopulatedModel();
        altered.setName("differentName");
        assertNotEquals(originalHash, altered.hashCode());

        altered = createPopulatedModel();
        altered.setTag("differentTag");
        assertNotEquals(originalHash, altered.hashCode());

        altered = createPopulatedModel();
        altered.setLineNumber(999);
        assertNotEquals(originalHash, altered.hashCode());
    }
}
