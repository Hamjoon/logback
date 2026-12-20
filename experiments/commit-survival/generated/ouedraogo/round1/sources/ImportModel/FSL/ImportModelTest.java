package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ImportModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter for {@code className}</li>
 *   <li>Protected {@code makeNewInstance()} – verifies type and distinctness</li>
 *   <li>Protected {@code mirror(Model)} – copies both ImportModel‑specific
 *       and {@link Model} fields</li>
 *   <li>{@link Model#duplicate(Model)} – deep‑copy behaviour for an
 *       {@code ImportModel} instance</li>
 * </ul>
 *
 * A tiny concrete subclass {@code TestableImportModel} is used to expose the
 * protected methods without resorting to reflection or mocking.
 */
public class ImportModelTest {

    /** Helper subclass that makes the protected methods public for testing. */
    private static class TestableImportModel extends ImportModel {
        @Override
        public ImportModel makeNewInstance() {
            // expose the protected implementation
            return super.makeNewInstance();
        }

        public void exposeMirror(Model that) {
            super.mirror(that);
        }
    }

    /* -------------------------------------------------------
     *  getClassName / setClassName
     * ------------------------------------------------------- */
    @Test
    public void testSetAndGetClassName() {
        ImportModel im = new ImportModel();

        // default is null
        assertNull(im.getClassName());

        // set a regular value
        im.setClassName("com.example.MyClass");
        assertEquals("com.example.MyClass", im.getClassName());

        // overwrite with another value
        im.setClassName("org.sample.AnotherClass");
        assertEquals("org.sample.AnotherClass", im.getClassName());

        // set empty string
        im.setClassName("");
        assertEquals("", im.getClassName());

        // set null again
        im.setClassName(null);
        assertNull(im.getClassName());
    }

    /* -------------------------------------------------------
     *  makeNewInstance()
     * ------------------------------------------------------- */
    @Test
    public void testMakeNewInstanceCreatesDistinctImportModel() {
        TestableImportModel original = new TestableImportModel();

        ImportModel newInstance = original.makeNewInstance();

        // The new instance must be an ImportModel, not the same object
        assertNotSame("makeNewInstance should return a new object", original, newInstance);
        assertThat(newInstance, instanceOf(ImportModel.class));

        // The freshly created instance should have all fields at their defaults
        assertNull(newInstance.getClassName());
        assertNull(newInstance.getTag());
        assertEquals(0, newInstance.getLineNumber());
        assertTrue(newInstance.getSubModels().isEmpty());
        assertNull(newInstance.getBodyText());
    }

    /* -------------------------------------------------------
     *  mirror(Model) – ImportModel specific field
     * ------------------------------------------------------- */
    @Test
    public void testMirrorCopiesClassName() {
        TestableImportModel source = new TestableImportModel();
        source.setClassName("com.foo.Bar");

        TestableImportModel target = new TestableImportModel();
        // ensure target starts with a different value
        target.setClassName("different");

        // perform the mirror operation
        target.exposeMirror(source);

        // className must be copied
        assertEquals("com.foo.Bar", target.getClassName());
    }

    /* -------------------------------------------------------
     *  mirror(Model) – inherited Model fields
     * ------------------------------------------------------- */
    @Test
    public void testMirrorCopiesSuperFields() {
        TestableImportModel source = new TestableImportModel();
        source.setClassName("src.Class");
        source.setTag("sourceTag");
        source.setLineNumber(42);
        source.addText("some body text");

        // add a sub‑model (use a plain Model instance)
        Model sub = new Model();
        sub.setTag("subTag");
        source.addSubModel(sub);

        TestableImportModel target = new TestableImportModel();

        // mirror the source onto the target
        target.exposeMirror(source);

        // verify ImportModel‑specific field
        assertEquals("src.Class", target.getClassName());

        // verify Model fields
        assertEquals("sourceTag", target.getTag());
        assertEquals(42, target.getLineNumber());
        assertEquals("some body text", target.getBodyText());

        // sub‑models list must contain a copy of the original sub‑model
        List<Model> targetSubs = target.getSubModels();
        assertThat(targetSubs, hasSize(1));
        Model copiedSub = targetSubs.get(0);
        assertEquals("subTag", copiedSub.getTag());

        // The sub‑model list instance must be different from the source list
        assertNotSame(source.getSubModels(), targetSubs);
    }

    /* -------------------------------------------------------
     *  Model.duplicate(Model) – deep copy semantics
     * ------------------------------------------------------- */
    @Test
    public void testDuplicateCreatesDeepCopyOfImportModel() {
        // Build the original ImportModel with a mixture of fields
        ImportModel original = new ImportModel();
        original.setClassName("original.Class");
        original.setTag("originalTag");
        original.setLineNumber(7);
        original.addText("original body");

        // add two sub‑models
        Model sub1 = new Model();
        sub1.setTag("sub1");
        original.addSubModel(sub1);

        Model sub2 = new Model();
        sub2.setTag("sub2");
        original.addSubModel(sub2);

        // Duplicate using the static helper
        Model duplicateModel = Model.duplicate(original);

        // The duplicate must be an ImportModel
        assertThat(duplicateModel, instanceOf(ImportModel.class));
        ImportModel copy = (ImportModel) duplicateModel;

        // Verify that all primitive / immutable fields are equal
        assertEquals(original.getClassName(), copy.getClassName());
        assertEquals(original.getTag(), copy.getTag());
        assertEquals(original.getLineNumber(), copy.getLineNumber());
        assertEquals(original.getBodyText(), copy.getBodyText());

        // Verify sub‑models are copied (same size, same tags) but are distinct objects
        List<Model> originalSubs = original.getSubModels();
        List<Model> copySubs = copy.getSubModels();

        assertThat(copySubs, hasSize(originalSubs.size()));
        for (int i = 0; i < originalSubs.size(); i++) {
            Model o = originalSubs.get(i);
            Model c = copySubs.get(i);
            assertEquals(o.getTag(), c.getTag());
            assertNotSame("Each sub‑model must be a distinct instance", o, c);
        }

        // Mutating the original after duplication must NOT affect the copy
        original.setClassName("modified.Class");
        original.setTag("modifiedTag");
        original.setLineNumber(99);
        original.addText("additional text");
        sub1.setTag("modifiedSub1");

        assertEquals("original.Class", copy.getClassName());
        assertEquals("originalTag", copy.getTag());
        assertEquals(7, copy.getLineNumber());
        assertEquals("original body", copy.getBodyText());
        assertEquals("sub1", copySubs.get(0).getTag()); // unchanged
    }

    /* -------------------------------------------------------
     *  duplicate with null className (edge case)
     * ------------------------------------------------------- */
    @Test
    public void testDuplicateHandlesNullClassName() {
        ImportModel original = new ImportModel();
        original.setClassName(null);
        original.setTag(null);
        original.setLineNumber(0);

        ImportModel copy = (ImportModel) Model.duplicate(original);

        assertNull(copy.getClassName());
        assertNull(copy.getTag());
        assertEquals(0, copy.getLineNumber());
        assertTrue(copy.getSubModels().isEmpty());
        assertNull(copy.getBodyText());
    }
}
