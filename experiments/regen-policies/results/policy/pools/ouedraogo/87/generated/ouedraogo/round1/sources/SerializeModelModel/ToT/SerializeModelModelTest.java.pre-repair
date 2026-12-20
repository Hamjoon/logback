package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SerializeModelModelTest {

    /**
     * Verify the default value of {@code file} is {@code null}
     * and that the getter/setter work as expected.
     */
    @Test
    public void testGetSetFile() {
        SerializeModelModel model = new SerializeModelModel();

        // default should be null
        assertNull("file should be null initially", model.getFile());

        // set a non‑null value
        String path = "logs/output.log";
        model.setFile(path);
        assertEquals("getter should return the value set via setter", path, model.getFile());

        // change to another value
        String other = "logs/other.log";
        model.setFile(other);
        assertEquals("setter should update the value", other, model.getFile());

        // set back to null
        model.setFile(null);
        assertNull("setter should allow null values", model.getFile());
    }

    /**
     * {@code makeNewInstance} is protected, but the test class resides in the same
     * package, therefore it can be invoked directly. The new instance must be a
     * fresh object of the same concrete type with default field values.
     */
    @Test
    public void testMakeNewInstance() {
        SerializeModelModel original = new SerializeModelModel();
        original.setFile("some/file");

        SerializeModelModel copy = original.makeNewInstance();

        // must be a different object
        assertNotSame("makeNewInstance should create a new instance", original, copy);
        // must be of the same concrete class
        assertEquals("new instance must be of SerializeModelModel class",
                SerializeModelModel.class, copy.getClass());
        // fields should be at their default state (null)
        assertNull("file field of new instance should be null", copy.getFile());
    }

    /**
     * Equality contract tests for {@code SerializeModelModel}.
     * Covers reflexivity, symmetry, transitivity, null handling,
     * different class handling and the influence of the {@code file}
     * property together with the super‑class state.
     */
    @Test
    public void testEqualsContract() {
        SerializeModelModel a = new SerializeModelModel();
        SerializeModelModel b = new SerializeModelModel();
        SerializeModelModel c = new SerializeModelModel();

        // reflexive
        assertTrue("object must be equal to itself", a.equals(a));

        // symmetric & transitive with default state (all fields null)
        assertTrue("two default objects should be equal", a.equals(b));
        assertTrue("symmetry", b.equals(a));
        assertTrue("transitivity", a.equals(c) && b.equals(c) && a.equals(b));

        // change file in one instance – should break equality
        a.setFile("file1");
        assertFalse("objects with different file values must not be equal", a.equals(b));
        assertFalse("symmetry with different values", b.equals(a));

        // make b match a
        b.setFile("file1");
        assertTrue("objects with same file value must be equal", a.equals(b));
        assertTrue("symmetry after matching values", b.equals(a));

        // null comparison
        assertFalse("object must not be equal to null", a.equals(null));

        // different class comparison
        Model other = new Model(); // plain Model instance
        assertFalse("different concrete classes must not be equal", a.equals(other));
    }

    /**
     * {@code hashCode} must be consistent with {@code equals}.
     * Equal objects must have identical hash codes, while unequal objects
     * are allowed (but not required) to have different hash codes.
     */
    @Test
    public void testHashCodeConsistency() {
        SerializeModelModel first = new SerializeModelModel();
        SerializeModelModel second = new SerializeModelModel();

        // both default – should be equal and thus have same hashCode
        assertEquals("default objects must be equal", first, second);
        assertEquals("hashCodes must match for equal objects", first.hashCode(), second.hashCode());

        // set same file – still equal, hashCode must stay equal
        String file = "shared.log";
        first.setFile(file);
        second.setFile(file);
        assertEquals("objects with same file must be equal", first, second);
        assertEquals("hashCodes must match when file is identical", first.hashCode(), second.hashCode());

        // change file in one instance – objects become unequal, hashCodes likely differ
        second.setFile("different.log");
        assertNotEquals("objects with different file must not be equal", first, second);
        // Not a strict requirement but we assert that hash codes differ in this concrete implementation
        assertThat("hashCodes are expected to differ after state change", first.hashCode(), not(equalTo(second.hashCode())));
    }

    /**
     * Verify that {@code equals} respects the super‑class equality.
     * The {@code Model} class defines {@code tag} and {@code lineNumber}
     * which participate in its own {@code equals}. By setting these
     * properties we can ensure that {@code SerializeModelModel.equals}
     * delegates to {@code super.equals}.
     */
    @Test
    public void testEqualsConsidersSuperState() {
        SerializeModelModel x = new SerializeModelModel();
        SerializeModelModel y = new SerializeModelModel();

        // same file, default super state – should be equal
        x.setFile("file.txt");
        y.setFile("file.txt");
        assertTrue("objects with identical super state should be equal", x.equals(y));

        // modify super state only in one instance
        x.setTag("tag1");
        assertFalse("different super-state must break equality", x.equals(y));

        // synchronize super state
        y.setTag("tag1");
        assertTrue("once super state matches again, objects should be equal", x.equals(y));

        // modify line number
        x.setLineNumber(42);
        assertFalse("different lineNumber must break equality", x.equals(y));

        // set same line number
        y.setLineNumber(42);
        assertTrue("objects become equal after matching lineNumber", x.equals(y));
    }

    /**
     * Ensure that the {@code toString} inherited from {@code Model}
     * does not throw and returns a non‑null string. This is a defensive
     * test to guarantee that our subclass does not break the contract.
     */
    @Test
    public void testToStringNonNull() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("any");
        String representation = model.toString();
        assertNotNull("toString should never return null", representation);
    }
}
