package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * Comprehensive JUnit‑4 test suite for {@link SerializeModelModel}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Getter / setter for the {@code file} property.</li>
 *   <li>Factory method {@code makeNewInstance()}.</li>
 *   <li>All contracts of {@code equals(Object)}:
 *       <ul>
 *         <li>reflexivity, symmetry, transitivity</li>
 *         <li>null comparison</li>
 *         <li>different class comparison</li>
 *         <li>different / same {@code file} values</li>
 *         <li>impact of inherited {@link Model} fields (e.g., {@code tag}, {@code lineNumber})</li>
 *       </ul>
 *   </li>
 *   <li>Consistency between {@code equals} and {@code hashCode}.</li>
 *   <li>Edge‑case values for {@code file} (null, empty, long, special characters).</li>
 * </ul>
 */
public class SerializeModelModelTest {

    /* --------------------------------------------------------------------- */
    /*  Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    /** Creates a {@link SerializeModelModel} with the supplied file value. */
    private SerializeModelModel create(String file) {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile(file);
        return model;
    }

    /** Populates the common {@link Model} fields of the given instance. */
    private void populateSuperFields(SerializeModelModel model, String tag, int lineNumber) {
        model.setTag(tag);
        model.setLineNumber(lineNumber);
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for getter / setter                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetSetFile_Null() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile(null);
        assertNull("File should be null after setting null", model.getFile());
    }

    @Test
    public void testGetSetFile_EmptyString() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("");
        assertEquals("File should be empty string", "", model.getFile());
    }

    @Test
    public void testGetSetFile_SpecialCharacters() {
        String special = "äöüß€©™\n\t\r";
        SerializeModelModel model = new SerializeModelModel();
        model.setFile(special);
        assertEquals("File should retain special characters", special, model.getFile());
    }

    @Test
    public void testGetSetFile_LongString() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();

        SerializeModelModel model = new SerializeModelModel();
        model.setFile(longString);
        assertEquals("File should retain long string", longString, model.getFile());
    }

    /* --------------------------------------------------------------------- */
    /*  Test for makeNewInstance()                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstance_ReturnsNewObject() {
        SerializeModelModel original = new SerializeModelModel();
        original.setFile("originalFile");
        original.setTag("originalTag");
        original.setLineNumber(42);

        SerializeModelModel copy = original.makeNewInstance();

        // The returned instance must be a different object of the same type.
        assertNotSame("makeNewInstance should return a new instance", original, copy);
        assertTrue("Returned instance must be of type SerializeModelModel",
                copy instanceof SerializeModelModel);

        // The new instance should have default values (null / 0) because
        // makeNewInstance creates a fresh object without copying state.
        assertNull("File should be null in freshly created instance", copy.getFile());
        assertNull("Tag should be null in freshly created instance", copy.getTag());
        assertEquals("Line number should be 0 in freshly created instance", 0, copy.getLineNumber());
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for equals()                                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEquals_Reflexive() {
        SerializeModelModel model = create("file.txt");
        assertTrue("Object must be equal to itself", model.equals(model));
    }

    @Test
    public void testEquals_Null() {
        SerializeModelModel model = create("file.txt");
        assertFalse("Object must not be equal to null", model.equals(null));
    }

    @Test
    public void testEquals_DifferentClass() {
        SerializeModelModel model = create("file.txt");
        Object other = new Object();
        assertFalse("Object must not be equal to an instance of another class", model.equals(other));
    }

    @Test
    public void testEquals_DifferentFile() {
        SerializeModelModel a = create("a.txt");
        SerializeModelModel b = create("b.txt");
        assertFalse("Objects with different file values must not be equal", a.equals(b));
    }

    @Test
    public void testEquals_SameFile() {
        SerializeModelModel a = create("same.txt");
        SerializeModelModel b = create("same.txt");
        assertTrue("Objects with same file values must be equal", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));
    }

    @Test
    public void testEquals_BothFilesNull() {
        SerializeModelModel a = create(null);
        SerializeModelModel b = create(null);
        assertTrue("Objects with both file null must be equal", a.equals(b));
    }

    @Test
    public void testEquals_OneFileNull() {
        SerializeModelModel a = create(null);
        SerializeModelModel b = create("notnull.txt");
        assertFalse("Object with null file must not equal object with non‑null file", a.equals(b));
    }

    @Test
    public void testEquals_WithSuperFieldsDifferent() {
        SerializeModelModel a = create("common.txt");
        SerializeModelModel b = create("common.txt");

        populateSuperFields(a, "tagA", 10);
        populateSuperFields(b, "tagB", 20); // different super fields

        // Since SerializeModelModel delegates to super.equals, the objects must be unequal.
        assertFalse("Objects differing in super fields must not be equal", a.equals(b));
    }

    @Test
    public void testEquals_WithSuperFieldsSame() {
        SerializeModelModel a = create("common.txt");
        SerializeModelModel b = create("common.txt");

        populateSuperFields(a, "sharedTag", 99);
        populateSuperFields(b, "sharedTag", 99);

        assertTrue("Objects with same super fields and same file must be equal", a.equals(b));
    }

    @Test
    public void testEquals_Transitive() {
        SerializeModelModel a = create("transitive.txt");
        SerializeModelModel b = create("transitive.txt");
        SerializeModelModel c = create("transitive.txt");

        populateSuperFields(a, "tag", 5);
        populateSuperFields(b, "tag", 5);
        populateSuperFields(c, "tag", 5);

        assertTrue(a.equals(b));
        assertTrue(b.equals(c));
        assertTrue(a.equals(c));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for hashCode()                                                  */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHashCode_ConsistentWithEquals_SameValues() {
        SerializeModelModel a = create("hash.txt");
        SerializeModelModel b = create("hash.txt");

        populateSuperFields(a, "sameTag", 123);
        populateSuperFields(b, "sameTag", 123);

        assertTrue("Objects that are equal must have same hashCode", a.equals(b));
        assertEquals("Hash codes must be identical for equal objects", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_DifferentFile() {
        SerializeModelModel a = create("file1.txt");
        SerializeModelModel b = create("file2.txt");

        // Even if hash codes collide by chance, the test verifies they are *allowed* to differ.
        // Therefore we only assert that unequal objects are *not required* to have different hash codes.
        // The assertion below checks the typical case where they differ.
        if (!a.equals(b)) {
            assertNotEquals("Unequal objects usually have different hash codes", a.hashCode(), b.hashCode());
        }
    }

    @Test
    public void testHashCode_NullFile() {
        SerializeModelModel a = create(null);
        SerializeModelModel b = create(null);

        populateSuperFields(a, null, 0);
        populateSuperFields(b, null, 0);

        assertEquals("Hash codes must match when file is null and super fields are equal",
                a.hashCode(), b.hashCode());
    }
}
