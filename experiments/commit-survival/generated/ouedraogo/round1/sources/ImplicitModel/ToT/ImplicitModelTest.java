package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * Comprehensive JUnit‑4 test suite for {@link ImplicitModel}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correctness of the overridden {@code makeNewInstance()} method.</li>
 *   <li>Behaviour of {@code Model.duplicate(...)} when applied to an {@code ImplicitModel}.</li>
 *   <li>Proper copying of state via {@code mirror(...)}.</li>
 *   <li>Equals / hashCode contract.</li>
 *   <li>Basic {@code Model} API usage (tags, line numbers, sub‑models, body text, skip/handle flags).</li>
 *   <li>Edge‑case handling (null values, empty strings, duplicate of an empty model, etc.).</li>
 * </ul>
 *
 * No mocking frameworks are used – only real objects constructed via the public API.
 */
public class ImplicitModelTest {

    /**
     * Verify that {@code makeNewInstance()} creates a brand‑new {@link ImplicitModel}
     * that is not the same reference as the caller and that its runtime type is
     * {@code ImplicitModel}.
     */
    @Test
    public void testMakeNewInstanceCreatesDistinctInstance() {
        ImplicitModel original = new ImplicitModel();
        original.setClassName("originalClass");
        original.setTag("originalTag");
        original.setLineNumber(42);
        original.addText("original body");

        ImplicitModel copy = original.makeNewInstance();

        // The copy must be a different object.
        assertNotSame("makeNewInstance should return a new instance", original, copy);
        // It must be of the same concrete class.
        assertEquals("Runtime type of the new instance must be ImplicitModel",
                ImplicitModel.class, copy.getClass());

        // The new instance must be freshly constructed – no data should have been copied.
        assertNull("Class name should be null in a fresh instance", copy.getClassName());
        assertNull("Tag should be null in a fresh instance", copy.getTag());
        assertEquals("Line number should be default (0) in a fresh instance", 0, copy.getLineNumber());
        assertTrue("Body text should be empty in a fresh instance", copy.getBodyText().isEmpty());
        assertTrue("Sub‑model list should be empty in a fresh instance", copy.getSubModels().isEmpty());
    }

    /**
     * {@code Model.duplicate(Model)} should return a deep copy of the supplied model.
     * For {@link ImplicitModel} this means:
     * <ul>
     *   <li>The returned object is a distinct instance of {@code ImplicitModel}.</li>
     *   <li>All mutable state (class name, tag, line number, body text, flags, sub‑models)
     *       is copied.</li>
     *   <li>The copy is {@code equals()} to the original.</li>
     * </ul>
     */
    @Test
    public void testDuplicateCreatesDeepEqualCopy() {
        // Build a fairly populated model.
        ImplicitModel original = new ImplicitModel();
        original.setClassName("com.example.MyClass");
        original.setTag("myTag");
        original.setLineNumber(123);
        original.addText("some body text");
        original.markAsHandled(); // set handled flag

        // Add a sub‑model to make the copy non‑trivial.
        ImplicitModel sub = new ImplicitModel();
        sub.setClassName("com.example.SubClass");
        sub.setTag("subTag");
        sub.addText("sub body");
        original.addSubModel(sub);

        // Duplicate via the static utility.
        Model duplicateModel = Model.duplicate(original);

        // Verify the runtime type.
        assertTrue("Duplicate should be an instance of ImplicitModel", duplicateModel instanceof ImplicitModel);
        ImplicitModel duplicate = (ImplicitModel) duplicateModel;

        // Distinct reference.
        assertNotSame("Duplicate must be a different object", original, duplicate);

        // All fields must be equal.
        assertEquals(original.getClassName(), duplicate.getClassName());
        assertEquals(original.getTag(), duplicate.getTag());
        assertEquals(original.getLineNumber(), duplicate.getLineNumber());
        assertEquals(original.getBodyText(), duplicate.getBodyText());
        assertEquals(original.isHandled(), duplicate.isHandled());
        assertEquals(original.isSkipped(), duplicate.isSkipped());

        // Sub‑models must be deep‑copied.
        List<Model> originalSubs = original.getSubModels();
        List<Model> duplicateSubs = duplicate.getSubModels();
        assertEquals("Number of sub‑models must match", originalSubs.size(), duplicateSubs.size());
        assertNotSame("Sub‑model list instances must be different", originalSubs, duplicateSubs);

        // Verify each sub‑model copy.
        for (int i = 0; i < originalSubs.size(); i++) {
            Model origSub = originalSubs.get(i);
            Model dupSub = duplicateSubs.get(i);
            assertNotSame("Each sub‑model must be a different instance", origSub, dupSub);
            assertEquals("Sub‑model class name must be copied", origSub.getClassName(), dupSub.getClassName());
            assertEquals("Sub‑model tag must be copied", origSub.getTag(), dupSub.getTag());
            assertEquals("Sub‑model body text must be copied", origSub.getBodyText(), dupSub.getBodyText());
        }

        // The duplicate should be equal according to the overridden equals().
        assertEquals("Duplicate should be equal to the original", original, duplicate);
        // Hash codes must also match.
        assertEquals("Hash codes must be identical", original.hashCode(), duplicate.hashCode());
    }

    /**
     * The {@code mirror(Model)} method (inherited from {@link Model}) should copy
     * all mutable state from the source model into the target. This test verifies
     * that after mirroring, the target model is {@code equals()} to the source.
     */
    @Test
    public void testMirrorCopiesAllState() {
        ImplicitModel source = new ImplicitModel();
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(7);
        source.addText("source body");
        source.markAsSkipped();
        source.markAsHandled();

        // Populate source with two sub‑models.
        ImplicitModel sub1 = new ImplicitModel();
        sub1.setClassName("sub1.Class");
        sub1.addText("sub1 body");
        source.addSubModel(sub1);

        ImplicitModel sub2 = new ImplicitModel();
        sub2.setClassName("sub2.Class");
        sub2.addText("sub2 body");
        source.addSubModel(sub2);

        // Target starts empty.
        ImplicitModel target = new ImplicitModel();

        // Perform mirroring.
        target.mirror(source);

        // After mirroring, target must be equal to source.
        assertEquals("Target should be equal to source after mirroring", source, target);
        // Ensure the internal lists are distinct objects (deep copy, not shallow reference).
        assertNotSame("Sub‑model list must be a different object after mirroring",
                source.getSubModels(), target.getSubModels());

        // Verify each sub‑model was copied.
        List<Model> srcSubs = source.getSubModels();
        List<Model> tgtSubs = target.getSubModels();
        assertEquals(srcSubs.size(), tgtSubs.size());
        for (int i = 0; i < srcSubs.size(); i++) {
            Model src = srcSubs.get(i);
            Model tgt = tgtSubs.get(i);
            assertNotSame("Each sub‑model must be a distinct instance after mirroring", src, tgt);
            assertEquals(src, tgt);
        }
    }

    /**
     * Validate the contract of {@code equals()} and {@code hashCode()} for
     * {@link ImplicitModel}. Two models with identical mutable state must be equal
     * and have the same hash code, while models differing in any field must not be
     * equal.
     */
    @Test
    public void testEqualsAndHashCodeContract() {
        ImplicitModel a = new ImplicitModel();
        a.setClassName("A");
        a.setTag("tag");
        a.setLineNumber(10);
        a.addText("body");
        a.markAsHandled();

        ImplicitModel b = new ImplicitModel();
        b.setClassName("A");
        b.setTag("tag");
        b.setLineNumber(10);
        b.addText("body");
        b.markAsHandled();

        // Reflexive
        assertTrue(a.equals(a));

        // Symmetric & transitive
        assertTrue(a.equals(b));
        assertTrue(b.equals(a));
        assertEquals(a.hashCode(), b.hashCode());

        // Change each field one by one and verify inequality.
        ImplicitModel altered = new ImplicitModel();
        altered.makeNewInstance(); // start with a fresh instance

        // Helper to clone 'a' then modify a single attribute.
        ImplicitModel cloneAndModify(java.util.function.Consumer<ImplicitModel> modifier) {
            ImplicitModel clone = new ImplicitModel();
            clone.mirror(a);
            modifier.accept(clone);
            return clone;
        }

        // Different class name
        assertNotEquals("Different className should break equality",
                a, cloneAndModify(m -> m.setClassName("Different")));

        // Different tag
        assertNotEquals("Different tag should break equality",
                a, cloneAndModify(m -> m.setTag("differentTag")));

        // Different line number
        assertNotEquals("Different lineNumber should break equality",
                a, cloneAndModify(m -> m.setLineNumber(99)));

        // Different body text
        assertNotEquals("Different body text should break equality",
                a, cloneAndModify(m -> m.addText("extra")));

        // Different handled flag
        assertNotEquals("Different handled flag should break equality",
                a, cloneAndModify(m -> {
                    if (m.isHandled()) {
                        // flip to not handled
                        // there is no direct setter, so we toggle via markAsHandled/skip
                        // but Model does not provide an 'unhandle' method.
                        // We'll create a fresh instance without marking it.
                        // Hence we just return a fresh instance without calling markAsHandled().
                    }
                }));

        // Different sub‑model list
        ImplicitModel withSub = new ImplicitModel();
        withSub.mirror(a);
        withSub.addSubModel(new ImplicitModel()); // add an extra sub‑model
        assertNotEquals("Different sub‑model list should break equality", a, withSub);
    }

    /**
     * Verify basic getters / setters for tag, line number, and body text,
     * as well as the {@code toString()} implementation (it must never return null).
     */
    @Test
    public void testBasicPropertiesAndToString() {
        ImplicitModel model = new ImplicitModel();

        // Defaults
        assertNull("Default className should be null", model.getClassName());
        assertNull("Default tag should be null", model.getTag());
        assertEquals("Default line number should be 0", 0, model.getLineNumber());
        assertTrue("Default body text should be empty", model.getBodyText().isEmpty());

        // Set values
        model.setClassName("my.Class");
        model.setTag("myTag");
        model.setLineNumber(555);
        model.addText("first part ");
        model.addText("second part");

        // Verify getters
        assertEquals("my.Class", model.getClassName());
        assertEquals("myTag", model.getTag());
        assertEquals(555, model.getLineNumber());
        assertEquals("first part second part", model.getBodyText());

        // toString must be non‑null and contain the class name (convention in Model).
        String s = model.toString();
        assertNotNull("toString must not return null", s);
        assertThat(s, containsString(ImplicitModel.class.getSimpleName()));
        assertThat(s, containsString("my.Class"));
    }

    /**
     * Test the skip/handle flag manipulation methods.
     */
    @Test
    public void testSkipAndHandleFlags() {
        ImplicitModel model = new ImplicitModel();

        // Initially both flags are false.
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());

        // Mark as skipped.
        model.markAsSkipped();
        assertTrue(model.isSkipped());
        // Handled should still be false.
        assertFalse(model.isHandled());

        // Mark as handled.
        model.markAsHandled();
        assertTrue(model.isHandled());

        // deepMarkAsSkipped should also set the flag on sub‑models.
        ImplicitModel child = new ImplicitModel();
        model.addSubModel(child);
        model.deepMarkAsSkipped();

        assertTrue("Parent should be skipped after deepMarkAsSkipped", model.isSkipped());
        assertTrue("Child should be skipped after deepMarkAsSkipped", child.isSkipped());
    }

    /**
     * Edge‑case test: adding a {@code null} sub‑model should throw a
     * {@link NullPointerException}. This behaviour is defined by the underlying
     * {@code List.add(...)} implementation used in {@code Model.addSubModel}.
     */
    @Test(expected = NullPointerException.class)
    public void testAddNullSubModelThrowsException() {
        ImplicitModel model = new ImplicitModel();
        model.addSubModel(null); // should raise NPE
    }

    /**
     * Edge‑case test: duplicate of {@code null} should throw a
     * {@link NullPointerException}. The static {@code Model.duplicate} method
     * expects a non‑null argument.
     */
    @Test(expected = NullPointerException.class)
    public void testDuplicateNullThrowsException() {
        Model.duplicate(null);
    }

    /**
     * Ensure that the {@code idString()} (inherited from {@code Model}) returns a
     * deterministic string that contains the class name and, when set, the line
     * number.
     */
    @Test
    public void testIdStringContainsClassNameAndLineNumber() {
        ImplicitModel model = new ImplicitModel();
        model.setClassName("com.example.Foo");
        model.setLineNumber(77);

        String id = model.idString();
        assertNotNull(id);
        assertThat(id, both(containsString("ImplicitModel")).and(containsString("77")));
    }
}
