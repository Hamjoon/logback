package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SerializeModelModelTest {

    /**
     * Helper subclass that exposes the protected {@code makeNewInstance}
     * method so that it can be tested.
     */
    private static class ExposedSerializeModelModel extends SerializeModelModel {
        public SerializeModelModel exposeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    public void testGetSetFile() {
        SerializeModelModel model = new SerializeModelModel();

        // default value should be null
        assertNull("File should be null before being set", model.getFile());

        // set a non‑null value and verify getter
        String filePath = "/tmp/logback.xml";
        model.setFile(filePath);
        assertEquals("Getter should return the value set by setter", filePath, model.getFile());

        // set null explicitly and verify
        model.setFile(null);
        assertNull("Getter should return null after setting null", model.getFile());
    }

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        ExposedSerializeModelModel model = new ExposedSerializeModelModel();
        SerializeModelModel newInstance = model.exposeMakeNewInstance();

        assertNotNull("makeNewInstance should not return null", newInstance);
        assertNotSame("New instance should be a different object", model, newInstance);
        // The new instance should be of the same concrete class
        assertEquals("New instance should be of type SerializeModelModel",
                SerializeModelModel.class, newInstance.getClass());
    }

    @Test
    public void testEqualsAndHashCodeReflexiveSymmetricTransitive() {
        SerializeModelModel m1 = new SerializeModelModel();
        SerializeModelModel m2 = new SerializeModelModel();
        SerializeModelModel m3 = new SerializeModelModel();

        // all fields default (null) -> they should be equal
        assertTrue("Reflexive: object must equal itself", m1.equals(m1));
        assertTrue(m1.equals(m2) && m2.equals(m1));
        assertTrue(m1.equals(m2) && m2.equals(m3) && m1.equals(m3)); // transitive

        // hashCodes must be equal when objects are equal
        assertEquals(m1.hashCode(), m2.hashCode());

        // change file on one instance -> objects become different
        m2.setFile("file.txt");
        assertFalse("Objects with different file values must not be equal", m1.equals(m2));
        assertNotEquals(m1.hashCode(), m2.hashCode());

        // make them equal again by setting the same file
        m1.setFile("file.txt");
        assertTrue("Objects with same file value should be equal", m1.equals(m2));
        assertEquals(m1.hashCode(), m2.hashCode());

        // also verify that super fields are taken into account
        m1.setTag("tag1");
        m2.setTag("tag2");
        assertFalse("Different tags (super field) must break equality", m1.equals(m2));

        // bring tags back to same value
        m2.setTag("tag1");
        assertTrue("Now tags match, objects should be equal again", m1.equals(m2));
        assertEquals(m1.hashCode(), m2.hashCode());
    }

    @Test
    public void testEqualsWithDifferentClassAndNull() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("a.txt");

        // comparison with null
        assertFalse("Model must not be equal to null", model.equals(null));

        // comparison with an object of different class
        Model other = new Model() {
            @Override
            protected Model makeNewInstance() {
                return null;
            }
        };
        assertFalse("Model must not be equal to an instance of a different class", model.equals(other));
    }

    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        SerializeModelModel original = new SerializeModelModel();
        original.setFile("duplicate.xml");
        original.setTag("duplicateTag");
        original.setLineNumber(42);
        original.addText("some body text");

        Model copy = Model.duplicate(original);

        assertNotSame("duplicate should return a new object", original, copy);
        assertTrue("duplicate should be equal to the original", original.equals(copy));
        assertTrue("duplicate should also be equal in the other direction", copy.equals(original));
        assertEquals("hashCode must be the same for equal objects", original.hashCode(), copy.hashCode());

        // Mutate the copy and ensure original does not change (basic deep copy sanity)
        if (copy instanceof SerializeModelModel) {
            ((SerializeModelModel) copy).setFile("changed.xml");
            assertNotEquals("After mutation, copy should not be equal to original", original, copy);
        }
    }

    @Test
    public void testMirrorCopiesSuperFieldsButNotFile() throws Exception {
        SerializeModelModel source = new SerializeModelModel();
        source.setFile("source.xml");
        source.setTag("sourceTag");
        source.setLineNumber(100);
        source.addText("source text");

        SerializeModelModel target = new SerializeModelModel();
        target.setFile("target.xml");
        target.setTag("oldTag");
        target.setLineNumber(1);
        target.addText("old text");

        // Use reflection to invoke the protected mirror method
        java.lang.reflect.Method mirrorMethod = Model.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        // Super fields should have been copied
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());

        // The 'file' field defined in SerializeModelModel is NOT handled by Model.mirror,
        // so it must remain unchanged.
        assertEquals("File field should remain unchanged after mirror", "target.xml", target.getFile());
    }
}
