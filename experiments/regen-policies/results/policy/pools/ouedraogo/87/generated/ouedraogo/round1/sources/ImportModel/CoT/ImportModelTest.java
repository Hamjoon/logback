package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImportModelTest {

    /**
     * Helper subclass that makes the protected methods of {@link ImportModel}
     * publicly accessible for testing.
     */
    private static class TestableImportModel extends ImportModel {
        @Override
        public ImportModel makeNewInstance() {
            return super.makeNewInstance();
        }

        @Override
        public void mirror(Model that) {
            super.mirror(that);
        }
    }

    /**
     * List of public methods in ImportModel (excluding inherited ones):
     * <ul>
     *   <li>String getClassName()</li>
     *   <li>void setClassName(String className)</li>
     * </ul>
     */

    // -----------------------------------------------------------------------
    // Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testSetAndGetClassName_normalValue() {
        ImportModel im = new ImportModel();
        String expected = "ch.qos.logback.core.Appender";
        im.setClassName(expected);
        assertEquals("Getter should return the value set by setter", expected, im.getClassName());
    }

    @Test
    public void testSetAndGetClassName_nullValue() {
        ImportModel im = new ImportModel();
        im.setClassName(null);
        assertNull("Getter should return null when setter was given null", im.getClassName());
    }

    @Test
    public void testSetAndGetClassName_emptyString() {
        ImportModel im = new ImportModel();
        im.setClassName("");
        assertEquals("Getter should return empty string when setter was given empty string",
                "", im.getClassName());
    }

    @Test
    public void testSetAndGetClassName_whitespace() {
        ImportModel im = new ImportModel();
        String ws = "   ";
        im.setClassName(ws);
        assertEquals("Getter should preserve whitespace", ws, im.getClassName());
    }

    // -----------------------------------------------------------------------
    // Tests for protected makeNewInstance()
    // -----------------------------------------------------------------------

    @Test
    public void testMakeNewInstance_createsFreshInstance() {
        TestableImportModel original = new TestableImportModel();
        original.setClassName("original");
        ImportModel fresh = original.makeNewInstance();

        assertNotSame("makeNewInstance should return a new object", original, fresh);
        assertTrue("Returned object must be an ImportModel", fresh instanceof ImportModel);
        assertNull("New instance should have null className by default", fresh.getClassName());
    }

    // -----------------------------------------------------------------------
    // Tests for protected mirror()
    // -----------------------------------------------------------------------

    @Test
    public void testMirror_copiesClassName() {
        TestableImportModel source = new TestableImportModel();
        source.setClassName("sourceClass");
        TestableImportModel target = new TestableImportModel(); // className initially null

        target.mirror(source);
        assertEquals("Mirror should copy className from source to target",
                "sourceClass", target.getClassName());
    }

    @Test
    public void testMirror_overwritesExistingClassName() {
        TestableImportModel source = new TestableImportModel();
        source.setClassName("newValue");
        TestableImportModel target = new TestableImportModel();
        target.setClassName("oldValue");

        target.mirror(source);
        assertEquals("Mirror should overwrite existing className", "newValue", target.getClassName());
    }

    @Test(expected = NullPointerException.class)
    public void testMirror_nullArgument_throwsNPE() {
        TestableImportModel target = new TestableImportModel();
        target.mirror(null); // should throw NPE because the method casts to ImportModel
    }

    @Test(expected = ClassCastException.class)
    public void testMirror_wrongModelType_throwsClassCastException() {
        TestableImportModel target = new TestableImportModel();
        Model other = new Model(); // plain Model, not ImportModel
        target.mirror(other); // cast inside mirror will fail
    }

    // -----------------------------------------------------------------------
    // Tests for Model.duplicate (static method) with ImportModel
    // -----------------------------------------------------------------------

    @Test
    public void testDuplicate_createsEqualCopy() {
        ImportModel original = new ImportModel();
        original.setClassName("duplicateMe");
        original.setTag("myTag");
        original.setLineNumber(42);

        Model copy = Model.duplicate(original);

        // The duplicate method returns a Model; we expect it to be an ImportModel
        assertTrue("Duplicate of ImportModel should also be an ImportModel", copy instanceof ImportModel);
        ImportModel copyImport = (ImportModel) copy;

        // Verify that the relevant fields are equal but objects are distinct
        assertEquals("className should be copied", original.getClassName(), copyImport.getClassName());
        assertEquals("tag should be copied", original.getTag(), copyImport.getTag());
        assertEquals("lineNumber should be copied", original.getLineNumber(), copyImport.getLineNumber());

        assertNotSame("Duplicate should be a different instance", original, copyImport);
    }

    @Test
    public void testDuplicate_withNullClassName() {
        ImportModel original = new ImportModel(); // className defaults to null
        Model copy = Model.duplicate(original);
        assertTrue(copy instanceof ImportModel);
        assertNull(((ImportModel) copy).getClassName());
    }

    // -----------------------------------------------------------------------
    // Additional edge‑case: large class name string
    // -----------------------------------------------------------------------

    @Test
    public void testSetAndGetClassName_veryLongString() {
        ImportModel im = new ImportModel();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        im.setClassName(longString);
        assertEquals("Getter should handle very long strings correctly", longString, im.getClassName());
    }
}
