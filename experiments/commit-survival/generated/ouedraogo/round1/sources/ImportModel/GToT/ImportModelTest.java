package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Comprehensive JUnit 4 test suite for {@link ImportModel}.
 *
 * The tests cover:
 *  - basic getter/setter behaviour,
 *  - handling of null / empty / very long strings,
 *  - the protected {@code makeNewInstance} factory method,
 *  - the {@code mirror} method (including inherited fields),
 *  - and general object contracts inherited from {@link Model}.
 */
public class ImportModelTest {

    /** Helper subclass to expose the protected methods for testing. */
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

    /* --------------------------------------------------------------------- *
     * Basic getter / setter tests
     * --------------------------------------------------------------------- */

    @Test
    public void testGetSetClassNameTypical() {
        ImportModel im = new ImportModel();
        assertNull("new instance should have null className", im.getClassName());

        im.setClassName("com.example.MyClass");
        assertEquals("className should be stored and retrieved", "com.example.MyClass", im.getClassName());
    }

    @Test
    public void testSetClassNameNull() {
        ImportModel im = new ImportModel();
        im.setClassName(null);
        assertNull("className should be null after setting null", im.getClassName());
    }

    @Test
    public void testSetClassNameEmpty() {
        ImportModel im = new ImportModel();
        im.setClassName("");
        assertEquals("empty string must be retained", "", im.getClassName());
    }

    @Test
    public void testSetClassNameVeryLong() {
        ImportModel im = new ImportModel();
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 10_000; i++) {
            sb.append('a');
        }
        String longString = sb.toString();

        im.setClassName(longString);
        assertEquals("very long className must be stored unchanged", longString, im.getClassName());
    }

    /* --------------------------------------------------------------------- *
     * makeNewInstance() tests (protected – accessed via subclass)
     * --------------------------------------------------------------------- */

    @Test
    public void testMakeNewInstanceCreatesFreshObject() {
        TestableImportModel original = new TestableImportModel();
        original.setClassName("Original");
        original.setTag("tag1");
        original.setLineNumber(42);

        ImportModel fresh = original.makeNewInstance();
        assertNotSame("fresh instance must be a different object", original, fresh);
        assertNull("fresh instance must start with null className", fresh.getClassName());
        assertNull("fresh instance must start with null tag", fresh.getTag());
        assertEquals("fresh instance must start with lineNumber 0", 0, fresh.getLineNumber());
    }

    /* --------------------------------------------------------------------- *
     * mirror() tests (protected – accessed via subclass)
     * --------------------------------------------------------------------- */

    @Test
    public void testMirrorCopiesClassName() {
        TestableImportModel source = new TestableImportModel();
        source.setClassName("SourceClass");
        source.setTag("sourceTag");
        source.setLineNumber(7);

        TestableImportModel dest = new TestableImportModel();
        dest.setClassName("DestClass");
        dest.setTag("destTag");
        dest.setLineNumber(99);

        dest.mirror(source);

        assertEquals("className must be copied from source", "SourceClass", dest.getClassName());
        assertEquals("tag must be copied from source", "sourceTag", dest.getTag());
        assertEquals("lineNumber must be copied from source", 7, dest.getLineNumber());
    }

    @Test
    public void testMirrorCopiesNullClassName() {
        TestableImportModel source = new TestableImportModel();
        source.setClassName(null);
        source.setTag("tag");
        source.setLineNumber(1);

        TestableImportModel dest = new TestableImportModel();
        dest.setClassName("NotNull");
        dest.mirror(source);

        assertNull("className should become null after mirroring a null source", dest.getClassName());
        assertEquals("tag must still be copied", "tag", dest.getTag());
    }

    @Test
    public void testMirrorOverwritesExistingClassName() {
        TestableImportModel source = new TestableImportModel();
        source.setClassName("NewClass");

        TestableImportModel dest = new TestableImportModel();
        dest.setClassName("OldClass");
        dest.mirror(source);

        assertEquals("Existing className must be overwritten by mirror", "NewClass", dest.getClassName());
    }

    /* --------------------------------------------------------------------- *
     * Additional sanity checks (equals / hashCode inherited from Model)
     * --------------------------------------------------------------------- */

    @Test
    public void testEqualsAndHashCodeConsistency() {
        ImportModel a = new ImportModel();
        a.setClassName("A");
        a.setTag("tag");
        a.setLineNumber(10);

        ImportModel b = new ImportModel();
        b.setClassName("A");
        b.setTag("tag");
        b.setLineNumber(10);

        // The equality contract is defined in Model; we just verify that two
        // identical objects are considered equal and have the same hash code.
        assertTrue("Objects with same state should be equal", a.equals(b));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());
    }
}
