package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SerializeModelModelTest {

    /** 
     * Helper to create a SerializeModelModel with the given file and optional tag.
     */
    private SerializeModelModel createModel(String file, String tag) {
        SerializeModelModel m = new SerializeModelModel();
        m.setFile(file);
        if (tag != null) {
            m.setTag(tag);
        }
        return m;
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Basic getter / setter tests                                        */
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
    public void testGetSetFile_RegularValue() {
        String path = "logs/app.log";
        SerializeModelModel model = new SerializeModelModel();
        model.setFile(path);
        assertEquals("File should return the value that was set", path, model.getFile());
    }

    /* --------------------------------------------------------------------- */
    /* 2.  Equality tests (equals method)                                    */
    /* --------------------------------------------------------------------- */

    @Test
    public void testEquals_Reflexive() {
        SerializeModelModel model = createModel("file.xml", null);
        assertTrue("Object must be equal to itself", model.equals(model));
    }

    @Test
    public void testEquals_Symmetric_SameValues() {
        SerializeModelModel a = createModel("config.xml", "tagA");
        SerializeModelModel b = createModel("config.xml", "tagA");
        assertTrue("Objects with same state must be equal (a.equals(b))", a.equals(b));
        assertTrue("Objects with same state must be equal (b.equals(a))", b.equals(a));
    }

    @Test
    public void testEquals_DifferentFile() {
        SerializeModelModel a = createModel("a.xml", null);
        SerializeModelModel b = createModel("b.xml", null);
        assertFalse("Objects with different file values must not be equal", a.equals(b));
    }

    @Test
    public void testEquals_DifferentSuperField_Tag() {
        // Superclass Model has a 'tag' field; differing tags should make equals false.
        SerializeModelModel a = createModel("common.xml", "tag1");
        SerializeModelModel b = createModel("common.xml", "tag2");
        assertFalse("Objects with different super‑class fields must not be equal", a.equals(b));
    }

    @Test
    public void testEquals_NullComparison() {
        SerializeModelModel model = createModel("some.xml", null);
        assertFalse("Object must not be equal to null", model.equals(null));
    }

    @Test
    public void testEquals_DifferentClass() {
        SerializeModelModel model = createModel("file.xml", null);
        Object other = new Object();
        assertFalse("Object must not be equal to an instance of a different class", model.equals(other));
    }

    @Test
    public void testEquals_FileNullVsNonNull() {
        SerializeModelModel a = createModel(null, null);
        SerializeModelModel b = createModel("notNull.xml", null);
        assertFalse("One null file and one non‑null file must not be equal", a.equals(b));
    }

    @Test
    public void testEquals_BothFilesNull() {
        SerializeModelModel a = createModel(null, null);
        SerializeModelModel b = createModel(null, null);
        assertTrue("Both files null and super fields equal should be equal", a.equals(b));
    }

    /* --------------------------------------------------------------------- */
    /* 3.  hashCode consistency with equals                                   */
    /* --------------------------------------------------------------------- */

    @Test
    public void testHashCode_EqualObjectsSameHash() {
        SerializeModelModel a = createModel("hash.xml", "sameTag");
        SerializeModelModel b = createModel("hash.xml", "sameTag");
        assertEquals("Equal objects must have the same hashCode", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_DifferentFileDifferentHash() {
        SerializeModelModel a = createModel("file1.xml", null);
        SerializeModelModel b = createModel("file2.xml", null);
        // Not a strict requirement, but very likely different; we simply assert they are not guaranteed equal.
        assertNotEquals("Objects with different file values should ideally have different hashCodes", a.hashCode(), b.hashCode());
    }

    @Test
    public void testHashCode_DifferentSuperFieldDifferentHash() {
        SerializeModelModel a = createModel("same.xml", "tagA");
        SerializeModelModel b = createModel("same.xml", "tagB");
        assertNotEquals("Objects differing in superclass fields should produce different hashCodes", a.hashCode(), b.hashCode());
    }

    /* --------------------------------------------------------------------- */
    /* 4.  makeNewInstance (protected) – indirect verification via duplicate */
    /* --------------------------------------------------------------------- */

    @Test
    public void testDuplicateCreatesEqualInstance() {
        SerializeModelModel original = createModel("dup.xml", "dupTag");
        // Model.duplicate is a static public method that internally uses makeNewInstance()
        Model copy = Model.duplicate(original);
        assertTrue("Duplicate should be equal to the original", original.equals(copy));
        assertTrue("Duplicate should be instance of SerializeModelModel", copy instanceof SerializeModelModel);
    }
}
