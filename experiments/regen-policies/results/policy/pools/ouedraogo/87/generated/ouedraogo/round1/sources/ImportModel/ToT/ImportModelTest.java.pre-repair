package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImportModelTest {

    /**
     * Expert 1 – test for makeNewInstance()
     *
     * Verifies that the protected factory method returns a fresh {@link ImportModel}
     * instance whose {@code className} is initially {@code null} and that the
     * returned object is not the same as the caller.
     */
    @Test
    public void testMakeNewInstanceCreatesDistinctObject() throws Exception {
        ImportModel original = new ImportModel();
        original.setClassName("com.example.Foo");

        // use reflection to invoke the protected method
        java.lang.reflect.Method method = ImportModel.class.getDeclaredMethod("makeNewInstance");
        method.setAccessible(true);
        ImportModel copy = (ImportModel) method.invoke(original);

        // distinct instance
        assertNotSame("makeNewInstance should produce a new instance", original, copy);
        // className should be null because the new object has never been mirrored
        assertNull("New instance must start with a null className", copy.getClassName());
    }

    /**
     * Expert 2 – test for getter / setter of className
     *
     * Covers typical values, empty string and {@code null}.
     */
    @Test
    public void testGetSetClassNameTypicalAndEdgeCases() {
        ImportModel model = new ImportModel();

        // typical non‑empty value
        String typical = "org.myapp.Bar";
        model.setClassName(typical);
        assertEquals("Getter should return the value set via setter", typical, model.getClassName());

        // empty string
        model.setClassName("");
        assertEquals("Empty string should be stored unchanged", "", model.getClassName());

        // null value – the API does not forbid it
        model.setClassName(null);
        assertNull("Setter should allow null values", model.getClassName());
    }

    /**
     * Expert 3 – test for mirror() (including inherited fields)
     *
     * Ensures that {@code mirror} copies both the {@code className} defined in this
     * class and the fields defined in {@link Model} (e.g., tag and lineNumber).
     */
    @Test
    public void testMirrorCopiesAllRelevantState() {
        // source model with a full set of data
        ImportModel source = new ImportModel();
        source.setClassName("com.example.Source");
        source.setTag("sourceTag");
        source.setLineNumber(42);
        source.addText("some body text");

        // target model with different initial data
        ImportModel target = new ImportModel();
        target.setClassName("com.example.Target");
        target.setTag("targetTag");
        target.setLineNumber(7);
        target.addText("different text");

        // perform mirroring
        target.mirror(source);

        // className must be copied
        assertEquals("className should be mirrored", source.getClassName(), target.getClassName());

        // fields from Model must also be mirrored
        assertEquals("tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("lineNumber should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("body text should be mirrored", source.getBodyText(), target.getBodyText());

        // ensure that the sub‑model list is also the same reference (as per Model contract)
        assertSame("sub‑model list should be the same after mirroring",
                source.getSubModels(), target.getSubModels());
    }

    /**
     * Additional comprehensive test: duplicate()
     *
     * The static {@code Model.duplicate} method should produce a deep copy of the
     * supplied model. For {@link ImportModel} this means a new instance with the
     * same {@code className} and the same state of the base {@code Model} fields.
     */
    @Test
    public void testDuplicateCreatesEqualButDistinctImportModel() {
        ImportModel original = new ImportModel();
        original.setClassName("com.example.Duplicate");
        original.setTag("dupTag");
        original.setLineNumber(99);
        original.addText("duplicate body");

        Model duplicated = Model.duplicate(original);

        // The duplicate must be an ImportModel
        assertTrue("duplicate should be instance of ImportModel", duplicated instanceof ImportModel);
        ImportModel copy = (ImportModel) duplicated;

        // Objects must not be the same reference
        assertNotSame("duplicate must be a different instance", original, copy);

        // All relevant fields must be equal
        assertEquals("className must be duplicated", original.getClassName(), copy.getClassName());
        assertEquals("tag must be duplicated", original.getTag(), copy.getTag());
        assertEquals("lineNumber must be duplicated", original.getLineNumber(), copy.getLineNumber());
        assertEquals("body text must be duplicated", original.getBodyText(), copy.getBodyText());

        // Mutating the copy must NOT affect the original (deep copy semantics for mutable fields)
        copy.setClassName("com.example.Modified");
        copy.setTag("modifiedTag");
        copy.setLineNumber(1);
        copy.addText("extra text");

        assertNotEquals("className change in copy must not affect original", original.getClassName(), copy.getClassName());
        assertNotEquals("tag change in copy must not affect original", original.getTag(), copy.getTag());
        assertNotEquals("lineNumber change in copy must not affect original", original.getLineNumber(), copy.getLineNumber());
        assertThat("body text of original must not contain extra text added to copy",
                original.getBodyText(), not(containsString("extra text")));
    }
}
