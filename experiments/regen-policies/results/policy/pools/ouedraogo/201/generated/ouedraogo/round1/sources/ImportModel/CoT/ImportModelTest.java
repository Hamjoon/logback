package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ImportModelTest {

    /**
     * List of public methods in ImportModel (including inherited ones from Model):
     *
     *   String getClassName()
     *   void setClassName(String className)
     *
     * Inherited public methods from Model (relevant for mirror tests):
     *   String getTag()
     *   void setTag(String tag)
     *   int getLineNumber()
     *   void setLineNumber(int lineNumber)
     *   // ... other Model methods are not directly exercised here
     */

    /** 
     * Basic test for getter and setter of className.
     */
    @Test
    public void testGetSetClassName() {
        ImportModel im = new ImportModel();
        assertNull("Initially className should be null", im.getClassName());

        String expected = "com.example.MyClass";
        im.setClassName(expected);
        assertEquals("Getter should return the value set by setter", expected, im.getClassName());
    }

    /**
     * Edge‑case test: setting className to null.
     */
    @Test
    public void testSetClassNameToNull() {
        ImportModel im = new ImportModel();
        im.setClassName("initial");
        assertEquals("initial", im.getClassName());

        // set to null – the class does not guard against null, so it should simply store it.
        im.setClassName(null);
        assertNull("Getter should return null after setting null", im.getClassName());
    }

    /**
     * Test that makeNewInstance (protected) creates a new, distinct ImportModel.
     */
    @Test
    public void testMakeNewInstance() {
        ImportModel original = new ImportModel();
        original.setClassName("original");

        // makeNewInstance is protected but accessible because the test resides in the same package.
        ImportModel copy = original.makeNewInstance();

        assertNotSame("makeNewInstance should return a different instance", original, copy);
        assertNull("New instance should have null className by default", copy.getClassName());

        // Changing the copy must not affect the original.
        copy.setClassName("copy");
        assertEquals("original className should remain unchanged", "original", original.getClassName());
        assertEquals("copy className should be as set", "copy", copy.getClassName());
    }

    /**
     * Verify that mirror copies the className field from another ImportModel.
     */
    @Test
    public void testMirrorCopiesClassName() {
        ImportModel source = new ImportModel();
        source.setClassName("sourceClass");

        ImportModel target = new ImportModel();
        target.setClassName("targetClass");

        // invoke protected mirror
        target.mirror(source);

        assertEquals("After mirror, target should have source's className",
                "sourceClass", target.getClassName());
    }

    /**
     * Verify that mirror also copies the fields defined in the superclass Model.
     * This ensures that super.mirror(that) is correctly executed.
     */
    @Test
    public void testMirrorCopiesSuperFields() {
        ImportModel source = new ImportModel();
        source.setClassName("src");
        source.setTag("srcTag");
        source.setLineNumber(42);

        ImportModel target = new ImportModel();
        target.setClassName("tgt");
        target.setTag("tgtTag");
        target.setLineNumber(0);

        // Perform the mirror operation
        target.mirror(source);

        // Verify subclass field
        assertEquals("className should be mirrored", "src", target.getClassName());

        // Verify superclass fields
        assertEquals("tag should be mirrored", "srcTag", target.getTag());
        assertEquals("lineNumber should be mirrored", 42, target.getLineNumber());
    }

    /**
     * Edge‑case: mirror when source has null className and default superclass values.
     * The target should receive null for className and default values for other fields.
     */
    @Test
    public void testMirrorWithNullValues() {
        ImportModel source = new ImportModel(); // all fields default (null, 0, etc.)

        ImportModel target = new ImportModel();
        target.setClassName("nonNull");
        target.setTag("nonNullTag");
        target.setLineNumber(99);

        target.mirror(source);

        assertNull("className should become null after mirroring a source with null", target.getClassName());
        assertNull("tag should become null after mirroring a source with null", target.getTag());
        assertEquals("lineNumber should become 0 (default int) after mirroring", 0, target.getLineNumber());
    }
}
