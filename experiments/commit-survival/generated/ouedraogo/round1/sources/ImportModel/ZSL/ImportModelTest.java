package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ImportModel;
import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImportModelTest {

    /**
     * Verify that {@link ImportModel#makeNewInstance()} creates a fresh
     * {@link ImportModel} object that is not the same instance as the caller.
     */
    @Test
    public void testMakeNewInstanceCreatesNewObject() {
        ImportModel original = new ImportModel();
        original.setClassName("com.example.Foo");
        original.setTag("import");
        original.setLineNumber(42);

        ImportModel newInstance = original.makeNewInstance();

        // The new instance must be of the same concrete type
        assertThat(newInstance, instanceOf(ImportModel.class));

        // It must be a different object (no shared identity)
        assertNotSame("makeNewInstance should return a new object", original, newInstance);

        // The freshly created instance must have default (null/0) state
        assertNull("className should be null in a brand‑new instance", newInstance.getClassName());
        assertNull("tag should be null in a brand‑new instance", newInstance.getTag());
        assertEquals("lineNumber should be 0 in a brand‑new instance", 0, newInstance.getLineNumber());
    }

    /**
     * Ensure that the getter and setter for {@code className} work as expected,
     * including handling of {@code null} values.
     */
    @Test
    public void testGetSetClassName() {
        ImportModel model = new ImportModel();

        // default is null
        assertNull("Initially className should be null", model.getClassName());

        // set a non‑null value
        String className = "org.example.MyClass";
        model.setClassName(className);
        assertEquals("Getter should return the value set by the setter", className, model.getClassName());

        // set null explicitly
        model.setClassName(null);
        assertNull("Setter should allow null values", model.getClassName());
    }

    /**
     * Verify that {@link ImportModel#mirror(Model)} copies the {@code className}
     * from the source model and also delegates to the superclass implementation
     * for the common fields.
     */
    @Test
    public void testMirrorCopiesAllRelevantState() {
        // source model with a populated state
        ImportModel source = new ImportModel();
        source.setClassName("com.source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(100);
        source.addText("some body text");

        // target model with different initial state
        ImportModel target = new ImportModel();
        target.setClassName("com.target.Different");
        target.setTag("targetTag");
        target.setLineNumber(1);
        target.addText("old text");

        // Perform the mirror operation
        target.mirror(source);

        // Verify that ImportModel‑specific field is copied
        assertEquals("className should be mirrored from source", source.getClassName(), target.getClassName());

        // Verify that superclass fields are also mirrored
        assertEquals("tag should be mirrored from source", source.getTag(), target.getTag());
        assertEquals("lineNumber should be mirrored from source", source.getLineNumber(), target.getLineNumber());
        assertEquals("body text should be mirrored from source", source.getBodyText(), target.getBodyText());
    }

    /**
     * The static {@link Model#duplicate(Model)} method should create a deep copy
     * of an {@link ImportModel} instance. The copy must be equal in content but
     * not the same reference, and changes to the original after duplication must
     * not affect the copy.
     */
    @Test
    public void testDuplicateCreatesDeepCopy() {
        ImportModel original = new ImportModel();
        original.setClassName("org.example.Original");
        original.setTag("dupTag");
        original.setLineNumber(55);
        original.addText("original body");

        // Duplicate via the Model API
        Model dupModel = Model.duplicate(original);
        assertThat("duplicate should return an ImportModel", dupModel, instanceOf(ImportModel.class));

        ImportModel copy = (ImportModel) dupModel;

        // Verify that the copy has the same logical state
        assertEquals("className should be duplicated", original.getClassName(), copy.getClassName());
        assertEquals("tag should be duplicated", original.getTag(), copy.getTag());
        assertEquals("lineNumber should be duplicated", original.getLineNumber(), copy.getLineNumber());
        assertEquals("body text should be duplicated", original.getBodyText(), copy.getBodyText());

        // Verify that the two objects are distinct
        assertNotSame("duplicate should not be the same instance as the original", original, copy);

        // Mutate the original after duplication and ensure the copy remains unchanged
        original.setClassName("org.example.Modified");
        original.setTag("modifiedTag");
        original.setLineNumber(99);
        original.addText("additional text");

        assertNotEquals("className of copy should remain unchanged after original is modified",
                original.getClassName(), copy.getClassName());
        assertNotEquals("tag of copy should remain unchanged after original is modified",
                original.getTag(), copy.getTag());
        assertNotEquals("lineNumber of copy should remain unchanged after original is modified",
                original.getLineNumber(), copy.getLineNumber());
        assertThat("body text of copy should not contain the newly added text",
                copy.getBodyText(), not(containsString("additional text")));
    }

    /**
     * Verify that calling {@link ImportModel#mirror(Model)} with a model of a
     * different concrete type throws a {@link ClassCastException}. This guards
     * against accidental misuse of the API.
     */
    @Test(expected = ClassCastException.class)
    public void testMirrorWithWrongTypeThrowsException() {
        ImportModel importModel = new ImportModel();
        Model genericModel = new Model(); // plain Model instance

        // This should fail because genericModel is not an ImportModel
        importModel.mirror(genericModel);
    }

    /**
     * Ensure that {@link Model#deepMarkAsSkipped()} marks the model and any
     * sub‑models as skipped. Although this behaviour belongs to the superclass,
     * we include a sanity check to confirm that an {@link ImportModel}
     * participates correctly.
     */
    @Test
    public void testDeepMarkAsSkippedPropagatesToImportModel() {
        ImportModel parent = new ImportModel();
        ImportModel child = new ImportModel();
        parent.addSubModel(child);

        assertFalse("Initially parent should not be marked as skipped", parent.isSkipped());
        assertFalse("Initially child should not be marked as skipped", child.isSkipped());

        parent.deepMarkAsSkipped();

        assertTrue("Parent should be marked as skipped after deepMarkAsSkipped", parent.isSkipped());
        assertTrue("Child should also be marked as skipped", child.isSkipped());
    }
}
