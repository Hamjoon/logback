package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SerializeModelModelTest {

    /** 
     * Verify basic getter and setter for the {@code file} property,
     * including handling of {@code null} values.
     */
    @Test
    public void testGetSetFile() {
        SerializeModelModel model = new SerializeModelModel();

        // default should be null
        assertNull("File should be null initially", model.getFile());

        // set a non‑null value
        String path = "/tmp/logback.xml";
        model.setFile(path);
        assertEquals("Getter should return the value set by setter", path, model.getFile());

        // set null explicitly
        model.setFile(null);
        assertNull("Getter should return null after setting null", model.getFile());
    }

    /**
     * Ensure {@code makeNewInstance()} creates a fresh instance of the same concrete type,
     * with all fields (including those inherited from {@link Model}) in their default state.
     */
    @Test
    public void testMakeNewInstance() {
        SerializeModelModel original = new SerializeModelModel();
        original.setFile("original.xml");
        original.setTag("originalTag");
        original.setLineNumber(42);

        SerializeModelModel copy = original.makeNewInstance();

        // distinct object
        assertNotSame("makeNewInstance should return a new object", original, copy);
        // same concrete class
        assertEquals("makeNewInstance should return the same concrete class",
                SerializeModelModel.class, copy.getClass());

        // default state (no values copied)
        assertNull("File should be null in a fresh instance", copy.getFile());
        assertNull("Tag should be null in a fresh instance", copy.getTag());
        assertEquals("Line number should be 0 in a fresh instance", 0, copy.getLineNumber());
        assertTrue("Sub‑model list should be empty", copy.getSubModels().isEmpty());
    }

    /**
     * Test the {@code equals(Object)} contract:
     * reflexive, symmetric, transitive, null handling, type checking,
     * and that super‑class fields participate in the equality.
     */
    @Test
    public void testEqualsContract() {
        SerializeModelModel a = new SerializeModelModel();
        a.setFile("fileA.xml");
        a.setTag("tagA");
        a.setLineNumber(1);

        SerializeModelModel b = new SerializeModelModel();
        b.setFile("fileA.xml");
        b.setTag("tagA");
        b.setLineNumber(1);

        SerializeModelModel c = new SerializeModelModel();
        c.setFile("fileA.xml");
        c.setTag("tagA");
        c.setLineNumber(1);

        // reflexive
        assertTrue("Object must be equal to itself", a.equals(a));

        // symmetric
        assertTrue("a equals b", a.equals(b));
        assertTrue("b equals a", b.equals(a));

        // transitive
        assertTrue("b equals c", b.equals(c));
        assertTrue("a equals c (transitive)", a.equals(c));

        // consistency with hashCode
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // null comparison
        assertFalse("Object must not be equal to null", a.equals(null));

        // different class
        assertFalse("Object must not be equal to an instance of another class",
                a.equals(new Model()));

        // different file
        SerializeModelModel differentFile = new SerializeModelModel();
        differentFile.setFile("different.xml");
        differentFile.setTag("tagA");
        differentFile.setLineNumber(1);
        assertFalse("Objects with different file values must not be equal", a.equals(differentFile));

        // different super‑class field (tag)
        SerializeModelModel differentTag = new SerializeModelModel();
        differentTag.setFile("fileA.xml");
        differentTag.setTag("differentTag");
        differentTag.setLineNumber(1);
        assertFalse("Objects with different tag values must not be equal", a.equals(differentTag));

        // different super‑class field (line number)
        SerializeModelModel differentLine = new SerializeModelModel();
        differentLine.setFile("fileA.xml");
        differentLine.setTag("tagA");
        differentLine.setLineNumber(999);
        assertFalse("Objects with different line numbers must not be equal", a.equals(differentLine));
    }

    /**
     * Verify that {@code hashCode()} is consistent with {@code equals()}.
     * Equal objects must return the same hash code, while objects that differ
     * in any participating field are very likely to produce different hash codes.
     */
    @Test
    public void testHashCodeConsistency() {
        SerializeModelModel x = new SerializeModelModel();
        x.setFile("x.xml");
        x.setTag("tagX");
        x.setLineNumber(10);

        SerializeModelModel y = new SerializeModelModel();
        y.setFile("x.xml");
        y.setTag("tagX");
        y.setLineNumber(10);

        assertEquals("Equal objects must have identical hash codes", x.hashCode(), y.hashCode());

        // change a field that participates in equals/hashCode
        y.setFile("y.xml");
        assertNotEquals("Objects differing in file should have different hash codes",
                x.hashCode(), y.hashCode());

        // revert file and change a super‑class field
        y.setFile("x.xml");
        y.setTag("differentTag");
        assertNotEquals("Objects differing in tag should have different hash codes",
                x.hashCode(), y.hashCode());
    }

    /**
     * The {@code Model.duplicate(Model)} static method should create a deep copy.
     * The copy must be equal to the original but not be the same instance.
     */
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        SerializeModelModel original = new SerializeModelModel();
        original.setFile("dup.xml");
        original.setTag("dupTag");
        original.setLineNumber(77);
        original.addText("some body text");
        original.addSubModel(new SerializeModelModel()); // add a child to ensure deep copy

        Model duplicated = Model.duplicate(original);

        // The duplicated object should be of the same concrete type
        assertThat("Duplicate should be instance of SerializeModelModel",
                duplicated, instanceOf(SerializeModelModel.class));

        SerializeModelModel dup = (SerializeModelModel) duplicated;

        // Distinct reference
        assertNotSame("Duplicate must not be the same reference as original", original, dup);

        // Equality (including super‑class fields)
        assertEquals("Duplicate must be equal to original", original, dup);
        assertEquals("Hash codes of equal objects must match", original.hashCode(), dup.hashCode());

        // Ensure deep copy: modifying the original's sub‑model list must not affect the duplicate
        original.getSubModels().clear();
        assertFalse("Duplicate should retain its sub‑model after original is modified",
                dup.getSubModels().isEmpty());
    }

    /**
     * Verify that {@code toString()} (inherited from {@link Model}) does not throw
     * and contains class‑specific information such as the file name.
     */
    @Test
    public void testToStringDoesNotThrowAndContainsFile() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("logback.xml");
        String representation = model.toString();

        assertNotNull("toString must not return null", representation);
        assertThat("String representation should contain the file name",
                representation, containsString("logback.xml"));
    }
}
