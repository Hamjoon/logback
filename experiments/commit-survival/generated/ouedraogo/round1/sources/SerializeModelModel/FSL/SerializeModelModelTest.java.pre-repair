package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SerializeModelModelTest {

    /* -------------------------------------------------------------
     *  Basic getter / setter
     * ------------------------------------------------------------- */
    @Test
    public void testGetSetFile() {
        SerializeModelModel model = new SerializeModelModel();
        assertNull("file should be null initially", model.getFile());

        model.setFile("myFile.xml");
        assertEquals("myFile.xml", model.getFile());

        model.setFile(null);
        assertNull(model.getFile());
    }

    /* -------------------------------------------------------------
     *  makeNewInstance (protected) – visible because test is in the same package
     * ------------------------------------------------------------- */
    @Test
    public void testMakeNewInstanceCreatesNewObject() {
        SerializeModelModel original = new SerializeModelModel();
        original.setFile("original.xml");
        original.setTag("originalTag");
        original.setLineNumber(42);

        SerializeModelModel copy = original.makeNewInstance();

        // Different object reference
        assertNotSame(original, copy);
        // Same concrete type
        assertTrue(copy instanceof SerializeModelModel);
        // All fields are the default values (null / 0) – makeNewInstance does not copy state
        assertNull(copy.getFile());
        assertNull(copy.getTag());
        assertEquals(0, copy.getLineNumber());
    }

    /* -------------------------------------------------------------
     *  equals() – reflexive, symmetric, transitive, null handling,
     *  class check and super‑class fields influence
     * ------------------------------------------------------------- */
    @Test
    public void testEqualsReflexive() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("a.xml");
        assertTrue(model.equals(model));
    }

    @Test
    public void testEqualsSymmetricAndTransitive() {
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();
        SerializeModelModel c = new SerializeModelModel();

        a.setFile("common.xml");
        b.setFile("common.xml");
        c.setFile("common.xml");

        // make super‑class fields equal as well
        a.setTag("tag");
        b.setTag("tag");
        c.setTag("tag");
        a.setLineNumber(10);
        b.setLineNumber(10);
        c.setLineNumber(10);

        // symmetric
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));

        // transitive
        assertTrue(a.equals(c));
        assertTrue(b.equals(c));
    }

    @Test
    public void testEqualsWithNullAndDifferentClass() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("file.xml");

        assertFalse(model.equals(null));

        Model other = new Model(); // plain Model instance
        other.setTag("tag");
        assertFalse(model.equals(other));
    }

    @Test
    public void testEqualsDifferentFile() {
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();

        a.setFile("a.xml");
        b.setFile("b.xml");

        // super fields are equal (default values)
        assertFalse(a.equals(b));
    }

    @Test
    public void testEqualsOneFileNull() {
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();

        a.setFile(null);
        b.setFile("notNull.xml");

        assertFalse(a.equals(b));
        assertFalse(b.equals(a));
    }

    @Test
    public void testEqualsSuperFieldsMatter() {
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();

        a.setFile("same.xml");
        b.setFile("same.xml");

        // same file, but different tag (super field)
        a.setTag("tagA");
        b.setTag("tagB");

        assertFalse(a.equals(b));

        // make tags equal – now they should be equal
        b.setTag("tagA");
        assertTrue(a.equals(b));
    }

    /* -------------------------------------------------------------
     *  hashCode() – must be consistent with equals()
     * ------------------------------------------------------------- */
    @Test
    public void testHashCodeConsistencyWithEquals() {
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();

        a.setFile("hash.xml");
        b.setFile("hash.xml");
        a.setTag("sameTag");
        b.setTag("sameTag");
        a.setLineNumber(7);
        b.setLineNumber(7);

        assertTrue(a.equals(b));
        assertEquals(a.hashCode(), b.hashCode());

        // change a super‑field – hashCodes must diverge (not required by contract,
        // but the implementation uses super.hashCode())
        a.setTag("differentTag");
        assertFalse(a.equals(b));
        assertNotEquals(a.hashCode(), b.hashCode());
    }

    /* -------------------------------------------------------------
     *  Model.duplicate – the utility method should produce an equal copy
     * ------------------------------------------------------------- */
    @Test
    public void testDuplicateCreatesEqualCopy() {
        SerializeModelModel original = new SerializeModelModel();
        original.setFile("dup.xml");
        original.setTag("dupTag");
        original.setLineNumber(99);
        original.addText("some body text");

        Model duplicated = Model.duplicate(original);

        // The duplicate must be a distinct object of the same concrete class
        assertNotSame(original, duplicated);
        assertThat(duplicated, instanceOf(SerializeModelModel.class));

        SerializeModelModel dupCasted = (SerializeModelModel) duplicated;

        // All fields should be equal
        assertEquals(original.getFile(), dupCasted.getFile());
        assertEquals(original.getTag(), dupCasted.getTag());
        assertEquals(original.getLineNumber(), dupCasted.getLineNumber());
        assertEquals(original.getBodyText(), dupCasted.getBodyText());

        // Equality contract should hold between the two instances
        assertTrue(original.equals(dupCasted));
        assertTrue(dupCasted.equals(original));
        assertEquals(original.hashCode(), dupCasted.hashCode());
    }

    /* -------------------------------------------------------------
     *  toString() – not overridden, but we ensure it does not throw
     * ------------------------------------------------------------- */
    @Test
    public void testToStringDoesNotThrow() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("toString.xml");
        // any call to toString should succeed and return a non‑null string
        assertNotNull(model.toString());
    }
}
