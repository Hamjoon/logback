package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImportModelTest {

    /** 
     * Helper subclass to expose the protected methods of ImportModel for testing.
     */
    private static class TestableImportModel extends ImportModel {
        public ImportModel publicMakeNewInstance() {
            return super.makeNewInstance();
        }

        public void publicMirror(Model that) {
            super.mirror(that);
        }
    }

    // -----------------------------------------------------------------------
    // 1. List of public methods in ImportModel (including inherited ones)
    // -----------------------------------------------------------------------
    // From ImportModel:
    //   String getClassName()
    //   void setClassName(String className)
    // Inherited from Model (public):
    //   static Model duplicate(Model that)
    //   void markAsSkipped()
    //   void deepMarkAsSkipped()
    //   boolean isSkipped()
    //   boolean isUnhandled()
    //   boolean isHandled()
    //   void markAsHandled()
    //   String getTag()
    //   void setTag(String tag)
    //   int getLineNumber()
    //   void setLineNumber(int lineNumber)
    //   List<Model> getSubModels()
    //   void addSubModel(Model m)
    //   String getBodyText()
    //   void addText(String bodytext)
    //   String idString()
    //   int hashCode()
    //   boolean equals(Object obj)
    //   String toString()

    // -----------------------------------------------------------------------
    // 2. Basic functionality tests
    // -----------------------------------------------------------------------

    @Test
    public void testDefaultClassNameIsNull() {
        ImportModel im = new ImportModel();
        assertNull("Class name should be null by default", im.getClassName());
    }

    @Test
    public void testSetAndGetClassName() {
        ImportModel im = new ImportModel();
        String name = "com.example.MyClass";
        im.setClassName(name);
        assertEquals("Getter should return the value set by setter", name, im.getClassName());
    }

    @Test
    public void testSetClassNameToNull() {
        ImportModel im = new ImportModel();
        im.setClassName(null);
        assertNull("Getter should return null after setting null", im.getClassName());
    }

    @Test
    public void testSetClassNameToEmptyString() {
        ImportModel im = new ImportModel();
        im.setClassName("");
        assertEquals("Getter should return empty string after setting empty string", "", im.getClassName());
    }

    @Test
    public void testSetClassNameToLongString() {
        ImportModel im = new ImportModel();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();
        im.setClassName(longString);
        assertEquals("Getter should correctly handle a very long string", longString, im.getClassName());
    }

    // -----------------------------------------------------------------------
    // 3. Tests for protected makeNewInstance() via TestableImportModel
    // -----------------------------------------------------------------------

    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        TestableImportModel source = new TestableImportModel();
        source.setClassName("source.Class");
        ImportModel copy = source.publicMakeNewInstance();

        assertNotSame("makeNewInstance should return a new instance", source, copy);
        assertTrue("Returned instance should be of type ImportModel", copy instanceof ImportModel);
        // The new instance should have default state (className == null)
        assertNull("New instance should have null className initially", copy.getClassName());
    }

    // -----------------------------------------------------------------------
    // 4. Tests for protected mirror(Model) via TestableImportModel
    // -----------------------------------------------------------------------

    @Test
    public void testMirrorCopiesClassName() {
        TestableImportModel source = new TestableImportModel();
        source.setClassName("org.example.Source");

        TestableImportModel target = new TestableImportModel();
        target.setClassName("org.example.Target"); // set a different initial value

        target.publicMirror(source);

        assertEquals("Mirror should copy className from source to target",
                source.getClassName(), target.getClassName());
    }

    @Test(expected = ClassCastException.class)
    public void testMirrorWithWrongModelTypeThrowsClassCastException() {
        TestableImportModel source = new TestableImportModel();
        Model genericModel = new Model(); // plain Model, not ImportModel

        // This should fail because ImportModel.mirror casts the argument to ImportModel
        source.publicMirror(genericModel);
    }

    // -----------------------------------------------------------------------
    // 5. Tests for Model.duplicate (static factory that uses makeNewInstance & mirror)
    // -----------------------------------------------------------------------

    @Test
    public void testDuplicateCreatesEqualButDistinctImportModel() {
        ImportModel original = new ImportModel();
        original.setClassName("com.example.DuplicateTest");
        original.setTag("testTag");
        original.setLineNumber(42);

        Model duplicate = Model.duplicate(original);

        assertNotSame("Duplicate should be a different object", original, duplicate);
        assertTrue("Duplicate should be an instance of ImportModel", duplicate instanceof ImportModel);

        ImportModel dupImport = (ImportModel) duplicate;
        assertEquals("className should be copied", original.getClassName(), dupImport.getClassName());
        assertEquals("tag should be copied", original.getTag(), dupImport.getTag());
        assertEquals("lineNumber should be copied", original.getLineNumber(), dupImport.getLineNumber());
    }

    @Test(expected = NullPointerException.class)
    public void testDuplicateWithNullThrowsException() {
        Model.duplicate(null);
    }

    // -----------------------------------------------------------------------
    // 6. Additional sanity checks for inherited behavior (non‑mutating)
    // -----------------------------------------------------------------------

    @Test
    public void testInheritedSetAndGetTagDoesNotAffectClassName() {
        ImportModel im = new ImportModel();
        im.setClassName("my.Class");
        im.setTag("myTag");
        assertEquals("Class name should remain unchanged after setting tag", "my.Class", im.getClassName());
        assertEquals("Tag should be set correctly", "myTag", im.getTag());
    }

    @Test
    public void testToStringDoesNotThrowAndContainsClassNameWhenSet() {
        ImportModel im = new ImportModel();
        im.setClassName("some.Class");
        String repr = im.toString();
        assertNotNull("toString should never return null", repr);
        assertThat("toString should contain the class name when it is set", repr, containsString("some.Class"));
    }
}
