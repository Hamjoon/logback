package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;

/**
 * Unit tests for {@link ImportModel}.
 *
 * The tests focus on the public API of {@link ImportModel} and on the
 * protected methods {@code makeNewInstance()} and {@code mirror(Model)}.
 * A small concrete subclass is used to expose those protected members.
 */
public class ImportModelTest {

    /**
     * A concrete subclass that makes the protected methods of {@link ImportModel}
     * visible for the test suite.
     */
    private static class TestableImportModel extends ImportModel {
        /** Expose {@code makeNewInstance()} */
        @Override
        public ImportModel makeNewInstance() {
            return super.makeNewInstance();
        }

        /** Expose {@code mirror(Model)} */
        @Override
        public void mirror(Model that) {
            super.mirror(that);
        }
    }

    @Test
    public void testSetAndGetClassName() {
        ImportModel im = new ImportModel();

        // default is null
        assertNull(im.getClassName());

        // set to a regular value
        im.setClassName("com.example.MyClass");
        assertEquals("com.example.MyClass", im.getClassName());

        // change to another value
        im.setClassName("org.sample.AnotherClass");
        assertEquals("org.sample.AnotherClass", im.getClassName());

        // set to empty string
        im.setClassName("");
        assertEquals("", im.getClassName());

        // set back to null
        im.setClassName(null);
        assertNull(im.getClassName());
    }

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        TestableImportModel source = new TestableImportModel();
        source.setClassName("original.Class");

        ImportModel newInstance = source.makeNewInstance();

        // The new instance must be a different object
        assertNotSame(source, newInstance);
        // It must be an ImportModel
        assertTrue(newInstance instanceof ImportModel);
        // The freshly created instance must have a null className (no state is copied)
        assertNull(newInstance.getClassName());

        // Verify that altering the new instance does not affect the original
        newInstance.setClassName("new.Class");
        assertEquals("original.Class", source.getClassName());
        assertEquals("new.Class", newInstance.getClassName());
    }

    @Test
    public void testMirrorCopiesClassName() {
        TestableImportModel source = new TestableImportModel();
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(42);

        TestableImportModel target = new TestableImportModel();
        target.setClassName("target.Class");
        target.setTag("targetTag");
        target.setLineNumber(7);

        // Perform the mirror operation
        target.mirror(source);

        // className must be copied from source
        assertEquals("source.Class", target.getClassName());

        // The superclass fields are also expected to be mirrored.
        // (The concrete implementation of Model.mirror copies tag and line number.)
        assertEquals("sourceTag", target.getTag());
        assertEquals(42, target.getLineNumber());
    }

    @Test
    public void testMirrorHandlesNullClassName() {
        TestableImportModel source = new TestableImportModel();
        source.setClassName(null);
        source.setTag("nullTag");
        source.setLineNumber(0);

        TestableImportModel target = new TestableImportModel();
        target.setClassName("nonNull.Class");
        target.setTag("oldTag");
        target.setLineNumber(99);

        target.mirror(source);

        // className should become null after mirroring
        assertNull(target.getClassName());

        // Superclass fields should also be mirrored
        assertEquals("nullTag", target.getTag());
        assertEquals(0, target.getLineNumber());
    }

    @Test
    public void testDuplicateUtilityFromModelWorksWithImportModel() {
        // The static duplicate method is defined in Model and should return a deep copy.
        ImportModel original = new ImportModel();
        original.setClassName("dup.Class");
        original.setTag("dupTag");
        original.setLineNumber(123);

        Model copy = Model.duplicate(original);

        // The copy should be an ImportModel instance
        assertTrue(copy instanceof ImportModel);
        ImportModel copyImport = (ImportModel) copy;

        // Verify that the className has been copied
        assertEquals(original.getClassName(), copyImport.getClassName());

        // Verify that superclass state has been copied
        assertEquals(original.getTag(), copyImport.getTag());
        assertEquals(original.getLineNumber(), copyImport.getLineNumber());

        // Ensure that the two objects are distinct
        assertNotSame(original, copyImport);
    }
}
