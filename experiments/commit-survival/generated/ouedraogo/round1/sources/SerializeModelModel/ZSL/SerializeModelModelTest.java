package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SerializeModelModelTest {

    /** Helper to create a model with the given properties */
    private SerializeModelModel createModel(String file, String tag, int lineNumber) {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile(file);
        model.setTag(tag);
        model.setLineNumber(lineNumber);
        return model;
    }

    @Test
    public void testGetSetFile() {
        SerializeModelModel model = new SerializeModelModel();
        assertNull("File should be null initially", model.getFile());

        model.setFile("myLogFile.log");
        assertEquals("myLogFile.log", model.getFile());

        model.setFile(null);
        assertNull("File should be null after setting null", model.getFile());
    }

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        SerializeModelModel original = new SerializeModelModel();
        original.setFile("original.log");
        original.setTag("originalTag");
        original.setLineNumber(42);

        // makeNewInstance is protected; we are in the same package so we can call it directly
        SerializeModelModel fresh = original.makeNewInstance();

        assertNotNull("makeNewInstance should not return null", fresh);
        assertNotSame("fresh instance must be a different object", original, fresh);
        assertTrue("fresh instance must be of type SerializeModelModel",
                fresh instanceof SerializeModelModel);

        // All fields should be at their default values (null / 0)
        assertNull("File of fresh instance should be null", fresh.getFile());
        assertNull("Tag of fresh instance should be null", fresh.getTag());
        assertEquals("LineNumber of fresh instance should be 0", 0, fresh.getLineNumber());
    }

    @Test
    public void testEqualsReflexiveSymmetricTransitive() {
        SerializeModelModel a = createModel("file.log", "tagA", 10);
        SerializeModelModel b = createModel("file.log", "tagA", 10);
        SerializeModelModel c = createModel("file.log", "tagA", 10);

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // Transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    @Test
    public void testEqualsWithNullAndDifferentClass() {
        SerializeModelModel model = createModel("file.log", "tag", 5);
        assertFalse(model.equals(null));

        // Different class
        Model other = new Model(); // plain Model instance
        assertFalse(model.equals(other));
    }

    @Test
    public void testEqualsDifferentFile() {
        SerializeModelModel a = createModel("fileA.log", "sameTag", 1);
        SerializeModelModel b = createModel("fileB.log", "sameTag", 1);
        assertFalse("Models with different file values must not be equal", a.equals(b));
    }

    @Test
    public void testEqualsDifferentSuperclassFields() {
        // Same file but different tag
        SerializeModelModel a = createModel("shared.log", "tagA", 100);
        SerializeModelModel b = createModel("shared.log", "tagB", 100);
        assertFalse("Different tag values should make models unequal", a.equals(b));

        // Same file and tag but different line number
        SerializeModelModel c = createModel("shared.log", "tagA", 200);
        assertFalse("Different line numbers should make models unequal", a.equals(c));
    }

    @Test
    public void testHashCodeConsistencyWithEquals() {
        SerializeModelModel a = createModel("hash.log", "hashTag", 77);
        SerializeModelModel b = createModel("hash.log", "hashTag", 77);
        SerializeModelModel c = createModel("different.log", "hashTag", 77);

        // Equal objects must have same hash code
        assertTrue(a.equals(b));
        assertEquals("Hash codes must be equal for equal objects", a.hashCode(), b.hashCode());

        // Unequal objects may have different hash codes (not a requirement, but we check they are likely different)
        assertFalse(a.equals(c));
        // It's possible for hash codes to collide; we only assert that they are not *required* to be equal.
        // No assertion here to avoid flaky test.
    }

    @Test
    public void testEqualsAfterModifyingState() {
        SerializeModelModel model = createModel("mod.log", "modTag", 33);
        SerializeModelModel same = createModel("mod.log", "modTag", 33);
        assertEquals(model, same);

        // Change file
        model.setFile("new.log");
        assertNotEquals("Changing file should affect equality", model, same);

        // Revert file, change tag (super field)
        model.setFile("mod.log");
        model.setTag("differentTag");
        assertNotEquals("Changing tag should affect equality", model, same);
    }

    @Test
    public void testDuplicateCreatesEqualObject() {
        SerializeModelModel original = createModel("dup.log", "dupTag", 55);
        Model duplicate = Model.duplicate(original);
        assertNotNull(duplicate);
        assertTrue("Duplicate should be equal to original", original.equals(duplicate));
        assertEquals(original.hashCode(), duplicate.hashCode());
    }
}
