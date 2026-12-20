package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Objects;

/**
 * Comprehensive JUnit‑4 test suite for {@link SerializeModelModel}.
 *
 * The tests cover:
 * 1. Public API extraction (getFile, setFile, equals, hashCode).
 * 2. Basic functionality of each method.
 * 3. Edge‑case and exception scenarios (null values, empty strings,
 *    interaction with the inherited {@link Model} fields).
 * 4. Consistency between {@code equals} and {@code hashCode}.
 * 5. Verification of the protected {@code makeNewInstance()} contract.
 */
public class SerializeModelModelTest {

    /* --------------------------------------------------------------------- */
    /* Helper methods                                                       */
    /* --------------------------------------------------------------------- */

    /** Creates a {@link SerializeModelModel} with the given file value. */
    private SerializeModelModel newInstance(String file) {
        SerializeModelModel m = new SerializeModelModel();
        m.setFile(file);
        return m;
    }

    /** Creates a {@link SerializeModelModel} with the given file value
     *  and also sets a tag (a field defined in the superclass {@link Model}).
     */
    private SerializeModelModel newInstanceWithTag(String file, String tag) {
        SerializeModelModel m = newInstance(file);
        m.setTag(tag);
        return m;
    }

    /* --------------------------------------------------------------------- */
    /* 1. getFile / setFile – basic usage                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testGetAndSetFile_Basic() {
        SerializeModelModel model = new SerializeModelModel();
        assertNull("Initially file should be null", model.getFile());

        String path = "logs/app.log";
        model.setFile(path);
        assertEquals("Getter should return the value set by setter", path, model.getFile());

        // Change the value again to ensure mutability works
        String newPath = "/var/tmp/another.log";
        model.setFile(newPath);
        assertEquals("Getter should reflect the latest value", newPath, model.getFile());
    }

    @Test
    public void testSetFile_NullValue() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile(null);
        assertNull("File may be set to null without throwing", model.getFile());
    }

    @Test
    public void testSetFile_EmptyString() {
        SerializeModelModel model = new SerializeModelModel();
        model.setFile("");
        assertEquals("Empty string should be stored as‑is", "", model.getFile());
    }

    /* --------------------------------------------------------------------- */
    /* 2. equals – contract verification                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEquals_Reflexive() {
        SerializeModelModel m = newInstance("file.txt");
        assertTrue("Object must be equal to itself", m.equals(m));
    }

    @Test
    public void testEquals_NullComparison() {
        SerializeModelModel m = newInstance("file.txt");
        assertFalse("Object must not be equal to null", m.equals(null));
    }

    @Test
    public void testEquals_DifferentClass() {
        SerializeModelModel m = newInstance("file.txt");
        assertFalse("Object must not be equal to an instance of another class",
                m.equals("some string"));
    }

    @Test
    public void testEquals_SameFileSameSuperState() {
        SerializeModelModel a = newInstanceWithTag("common.txt", "tagA");
        SerializeModelModel b = newInstanceWithTag("common.txt", "tagA");
        assertTrue("Objects with identical state must be equal", a.equals(b));
        assertTrue("Equality must be symmetric", b.equals(a));
    }

    @Test
    public void testEquals_DifferentFileSameSuperState() {
        SerializeModelModel a = newInstanceWithTag("fileA.txt", "tag");
        SerializeModelModel b = newInstanceWithTag("fileB.txt", "tag");
        assertFalse("Different file values should make objects unequal", a.equals(b));
    }

    @Test
    public void testEquals_SameFileDifferentSuperState() {
        SerializeModelModel a = newInstanceWithTag("shared.txt", "tag1");
        SerializeModelModel b = newInstanceWithTag("shared.txt", "tag2");
        // The superclass Model stores the tag, so objects must not be equal.
        assertFalse("Different superclass state (tag) must break equality", a.equals(b));
    }

    @Test
    public void testEquals_BothFilesNullSameSuperState() {
        SerializeModelModel a = newInstanceWithTag(null, "sameTag");
        SerializeModelModel b = newInstanceWithTag(null, "sameTag");
        assertTrue("Both file fields null but other state equal → objects are equal", a.equals(b));
    }

    @Test
    public void testEquals_OneFileNullOtherNot() {
        SerializeModelModel a = newInstanceWithTag(null, "tag");
        SerializeModelModel b = newInstanceWithTag("notnull.txt", "tag");
        assertFalse("One null file and one non‑null file must be unequal", a.equals(b));
    }

    /* --------------------------------------------------------------------- */
    /* 3. hashCode – consistency with equals                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHashCode_EqualObjectsSameHash() {
        SerializeModelModel a = newInstanceWithTag("same.txt", "sameTag");
        SerializeModelModel b = newInstanceWithTag("same.txt", "sameTag");
        assertTrue("Objects that are equal must have identical hash codes", a.equals(b));
        assertEquals("Hash codes must be identical for equal objects", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_UnequalObjectsDifferentHash() {
        SerializeModelModel a = newInstanceWithTag("file1.txt", "tag1");
        SerializeModelModel b = newInstanceWithTag("file2.txt", "tag2");
        // Not a strict requirement, but a good sanity check.
        if (!a.equals(b)) {
            assertNotEquals("Unequal objects usually have different hash codes", a.hashCode(), b.hashCode());
        }
    }

    /* --------------------------------------------------------------------- */
    /* 4. makeNewInstance – protected factory method                         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstance_ReturnsNewSerializeModelModel() {
        SerializeModelModel original = new SerializeModelModel();
        // Use reflection to invoke the protected method.
        try {
            java.lang.reflect.Method m = SerializeModelModel.class
                    .getDeclaredMethod("makeNewInstance");
            m.setAccessible(true);
            Object newObj = m.invoke(original);
            assertNotNull("makeNewInstance must not return null", newObj);
            assertTrue("Returned object must be an instance of SerializeModelModel",
                    newObj instanceof SerializeModelModel);
            // Ensure it's a different instance (not the same reference)
            assertNotSame("Returned instance must be a new object", original, newObj);
        } catch (Exception e) {
            fail("Reflection invocation of makeNewInstance failed: " + e);
        }
    }

    /* --------------------------------------------------------------------- */
    /* 5. toString / idString (inherited) – sanity check (optional)         */
    /* --------------------------------------------------------------------- */

    @Test
    public void testToString_IncludesClassName() {
        SerializeModelModel model = newInstance("myfile.log");
        String repr = model.toString();
        assertNotNull("toString should never be null", repr);
        assertTrue("toString should contain class simple name",
                repr.contains(SerializeModelModel.class.getSimpleName()));
    }

    @Test
    public void testIdString_NotNull() {
        SerializeModelModel model = newInstance("idtest.log");
        String id = model.idString();
        assertNotNull("idString must not be null", id);
    }
}
