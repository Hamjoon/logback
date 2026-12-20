package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SerializeModelModelTest {

    /**
     * Verify that the default constructor creates an instance with a null {@code file}
     * and that {@code makeNewInstance()} returns a fresh instance of the same type.
     */
    @Test
    public void testMakeNewInstance() {
        SerializeModelModel original = new SerializeModelModel();
        original.setFile("original.xml");
        SerializeModelModel copy = original.makeNewInstance();

        // The copy should be a different object
        assertNotSame(original, copy);
        // It must be of the same concrete class
        assertTrue(copy instanceof SerializeModelModel);
        // Its {@code file} field should be null (default state)
        assertNull(copy.getFile());
    }

    /**
     * Basic getter/setter test for the {@code file} property.
     */
    @Test
    public void testGetSetFile() {
        SerializeModelModel model = new SerializeModelModel();

        // Initially null
        assertNull(model.getFile());

        // Set a non‑null value
        String path = "logs/serialize.xml";
        model.setFile(path);
        assertEquals(path, model.getFile());

        // Set to empty string
        model.setFile("");
        assertEquals("", model.getFile());

        // Set back to null
        model.setFile(null);
        assertNull(model.getFile());
    }

    /**
     * {@code equals(Object)} should be reflexive, symmetric, transitive and handle nulls.
     */
    @Test
    public void testEqualsReflexive() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("a.xml");
        assertTrue(model.equals(model));
    }

    @Test
    public void testEqualsNull() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("a.xml");
        assertFalse(model.equals(null));
    }

    @Test
    public void testEqualsDifferentClass() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("a.xml");
        Model other = new Model(); // plain Model instance
        assertFalse(model.equals(other));
    }

    @Test
    public void testEqualsDifferentFile() {
        SerializeModelModel m1 = new SerializeModelModel();
        SerializeModelModel m2 = new SerializeModelModel();
        m1.setFile("a.xml");
        m2.setFile("b.xml");
        // Superclass fields are equal (default values), but file differs
        assertFalse(m1.equals(m2));
        assertFalse(m2.equals(m1));
    }

    @Test
    public void testEqualsSameFile() {
        SerializeModelModel m1 = new SerializeModelModel();
        SerializeModelModel m2 = new SerializeModelModel();
        String file = "shared.xml";
        m1.setFile(file);
        m2.setFile(file);
        // Superclass fields are equal (default values) and file is equal
        assertTrue(m1.equals(m2));
        assertTrue(m2.equals(m1));
    }

    @Test
    public void testEqualsBothFileNull() {
        SerializeModelModel m1 = new SerializeModelModel();
        SerializeModelModel m2 = new SerializeModelModel();
        // Both file fields are null; super fields are default and equal
        assertTrue(m1.equals(m2));
    }

    /**
     * {@code hashCode()} must be consistent with {@code equals()}.
     */
    @Test
    public void testHashCodeConsistency() {
        SerializeModelModel m1 = new SerializeModelModel();
        SerializeModelModel m2 = new SerializeModelModel();
        m1.setFile("same.xml");
        m2.setFile("same.xml");

        assertTrue(m1.equals(m2));
        assertEquals(m1.hashCode(), m2.hashCode());
    }

    @Test
    public void testHashCodeWhenFileIsNull() {
        SerializeModelModel m1 = new SerializeModelModel();
        SerializeModelModel m2 = new SerializeModelModel();
        // Both have null file
        assertTrue(m1.equals(m2));
        assertEquals(m1.hashCode(), m2.hashCode());
    }

    @Test
    public void testHashCodeDifferentFiles() {
        SerializeModelModel m1 = new SerializeModelModel();
        SerializeModelModel m2 = new SerializeModelModel();
        m1.setFile("a.xml");
        m2.setFile("b.xml");
        // Objects are not equal, hash codes are allowed to differ (but not required)
        // We just ensure they are computed without throwing.
        int hash1 = m1.hashCode();
        int hash2 = m2.hashCode();
        assertThat(hash1, not(equalTo(hash2)));
    }
}
