package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Comprehensive JUnit4 test suite for {@link ImportModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Getter / setter for {@code className}</li>
 *   <li>Protected {@code makeNewInstance()} behavior via reflection</li>
 *   <li>Protected {@code mirror(Model)} copying of both ImportModel‑specific and inherited fields</li>
 *   <li>{@link Model#duplicate(Model)} which internally uses {@code makeNewInstance()} and {@code mirror()}</li>
 *   <li>Isolation between original and duplicated instances (no shared mutable state)</li>
 * </ul>
 */
public class ImportModelTest {

    /**
     * Verify the default value of {@code className} is {@code null}
     * and that the setter / getter work as expected.
     */
    @Test
    public void testGetSetClassName() {
        ImportModel model = new ImportModel();

        // default is null
        assertNull("className should be null initially", model.getClassName());

        // set a non‑null value
        model.setClassName("com.example.MyClass");
        assertEquals("className getter should return the value set",
                "com.example.MyClass", model.getClassName());

        // set null again
        model.setClassName(null);
        assertNull("className should be null after setting null", model.getClassName());
    }

    /**
     * Use reflection to invoke the protected {@code makeNewInstance()} method.
     * The returned object must be a fresh {@link ImportModel} whose
     * {@code className} is {@code null} and which is not the same instance
     * as the caller.
     */
    @Test
    public void testMakeNewInstanceViaReflection() throws Exception {
        ImportModel source = new ImportModel();
        source.setClassName("org.sample.Test");

        Method makeNewInstance = ImportModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstance.setAccessible(true);

        ImportModel newInstance = (ImportModel) makeNewInstance.invoke(source);

        assertNotSame("makeNewInstance must return a new object", source, newInstance);
        assertTrue("Returned instance must be of type ImportModel",
                newInstance instanceof ImportModel);
        // New instance should have its own (null) className
        assertNull("New instance should start with null className", newInstance.getClassName());
    }

    /**
     * Verify that the protected {@code mirror(Model)} method copies both
     * the ImportModel‑specific field {@code className} and the fields
     * defined in {@link Model} (tag, lineNumber, sub‑models, body text).
     */
    @Test
    public void testMirrorCopiesAllRelevantFields() throws Exception {
        // ---- source model -------------------------------------------------
        ImportModel source = new ImportModel();
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(42);
        source.addText("sourceBody");
        ImportModel sub = new ImportModel();
        sub.setClassName("sub.Class");
        source.addSubModel(sub);

        // ---- target model -------------------------------------------------
        ImportModel target = new ImportModel();
        target.setClassName("target.Class");
        target.setTag("targetTag");
        target.setLineNumber(99);
        target.addText("targetBody");

        // Invoke protected mirror via reflection
        Method mirrorMethod = ImportModel.class.getDeclaredMethod("mirror", Model.class);
        mirrorMethod.setAccessible(true);
        mirrorMethod.invoke(target, source);

        // Verify ImportModel‑specific field
        assertEquals("className should be copied from source", "source.Class", target.getClassName());

        // Verify inherited fields
        assertEquals("tag should be copied", "sourceTag", target.getTag());
        assertEquals("lineNumber should be copied", 42, target.getLineNumber());
        assertEquals("body text should be copied", "sourceBody", target.getBodyText());

        // Sub‑model list should be a different List instance but contain the same element(s)
        List<Model> sourceSubs = source.getSubModels();
        List<Model> targetSubs = target.getSubModels();
        assertNotSame("Sub‑model list instance must not be shared", sourceSubs, targetSubs);
        assertEquals("Sub‑model list size must be equal", sourceSubs.size(), targetSubs.size());
        assertSame("Sub‑model objects themselves are shallow‑copied (same reference)", sourceSubs.get(0), targetSubs.get(0));
    }

    /**
     * {@link Model#duplicate(Model)} creates a new instance via
     * {@code makeNewInstance()} and then mirrors the source.
     * This test ensures that the duplicated {@link ImportModel} has
     * identical visible state but is a distinct object.
     */
    @Test
    public void testDuplicateCreatesDeepCopy() {
        // Prepare original ImportModel
        ImportModel original = new ImportModel();
        original.setClassName("original.Class");
        original.setTag("origTag");
        original.setLineNumber(7);
        original.addText("original body");
        ImportModel child = new ImportModel();
        child.setClassName("child.Class");
        original.addSubModel(child);

        // Duplicate via the public API
        Model dupModel = Model.duplicate(original);
        assertTrue("Duplicate should be an ImportModel", dupModel instanceof ImportModel);
        ImportModel duplicate = (ImportModel) dupModel;

        // Verify that all fields are equal
        assertEquals("className must be duplicated", original.getClassName(), duplicate.getClassName());
        assertEquals("tag must be duplicated", original.getTag(), duplicate.getTag());
        assertEquals("lineNumber must be duplicated", original.getLineNumber(), duplicate.getLineNumber());
        assertEquals("body text must be duplicated", original.getBodyText(), duplicate.getBodyText());

        // Verify sub‑model list is a new list but contains the same child reference
        List<Model> originalSubs = original.getSubModels();
        List<Model> duplicateSubs = duplicate.getSubModels();
        assertNotSame("Sub‑model list should be a new list instance", originalSubs, duplicateSubs);
        assertEquals("Sub‑model list size must match", originalSubs.size(), duplicateSubs.size());
        assertSame("Sub‑model objects are shallow‑copied (same reference)", originalSubs.get(0), duplicateSubs.get(0));

        // Ensure the duplicate is a distinct object
        assertNotSame("duplicate must not be the same instance as original", original, duplicate);

        // Mutate original after duplication and confirm duplicate stays unchanged
        original.setClassName("modified.Class");
        original.setTag("modifiedTag");
        original.addText("extra text");
        assertNotEquals("duplicate's className must remain unchanged after original mutation",
                original.getClassName(), duplicate.getClassName());
        assertNotEquals("duplicate's tag must remain unchanged after original mutation",
                original.getTag(), duplicate.getTag());
        assertFalse("duplicate's body text must not contain the extra text",
                duplicate.getBodyText().contains("extra text"));
    }

    /**
     * Verify that {@code equals(Object)} and {@code hashCode()} behave
     * consistently for two ImportModel instances with identical state.
     * This indirectly tests the inheritance implementation from {@link Model}.
     */
    @Test
    public void testEqualsAndHashCodeConsistency() {
        ImportModel a = new ImportModel();
        a.setClassName("same.Class");
        a.setTag("sameTag");
        a.setLineNumber(1);
        a.addText("same body");

        ImportModel b = new ImportModel();
        b.setClassName("same.Class");
        b.setTag("sameTag");
        b.setLineNumber(1);
        b.addText("same body");

        assertTrue("Objects with identical state must be equal", a.equals(b));
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // Change a single field and verify inequality
        b.setClassName("different.Class");
        assertFalse("Objects differing in className must not be equal", a.equals(b));
    }
}
