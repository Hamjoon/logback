package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * JUnit‑4 test suite for {@link ImplicitModel}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>Object creation via the protected {@code makeNewInstance} method.</li>
 *   <li>Correct copying behaviour of {@code duplicate} and {@code mirror}.</li>
 *   <li>Inherited properties from {@link ComponentModel} and {@link Model}
 *       such as {@code className}, {@code tag}, {@code lineNumber},
 *       sub‑model handling and the skip/handled flags.</li>
 *   <li>Standard {@code Object} contracts ({@code equals}, {@code hashCode},
 *       {@code toString}).</li>
 *   <li>Edge cases like passing {@code null} to {@code mirror} and
 *       verifying that a new instance is not the same object as the source.</li>
 * </ul>
 *
 * <p>Because {@code makeNewInstance} and {@code mirror} are {@code protected},
 * a small test‑only subclass {@code TestableImplicitModel} is introduced that
 * exposes these methods as {@code public}.  This does not alter the production
 * code and complies with the restriction to use only the library’s public API.
 */
public class ImplicitModelTest {

    /**
     * Helper subclass that exposes the protected methods of {@link ImplicitModel}
     * for testing purposes.
     */
    private static class TestableImplicitModel extends ImplicitModel {
        @Override
        public ImplicitModel makeNewInstance() {
            return super.makeNewInstance();
        }

        public void publicMirror(Model that) {
            super.mirror(that);
        }
    }

    /**
     * Verify that {@code makeNewInstance} creates a fresh {@link ImplicitModel}
     * instance of the correct runtime type and that the new instance is not
     * the same as the source.
     */
    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        TestableImplicitModel original = new TestableImplicitModel();
        ImplicitModel copy = original.makeNewInstance();

        assertNotNull("makeNewInstance must not return null", copy);
        assertTrue("Returned object must be an ImplicitModel", copy instanceof ImplicitModel);
        assertNotSame("Returned object must be a different instance", original, copy);
    }

    /**
     * Test that {@code duplicate} creates a deep copy that is equal (by
     * {@code equals}) but not the same reference, and that mutable fields are
     * indeed copied.
     */
    @Test
    public void testDuplicateCreatesDeepCopy() {
        ImplicitModel model = new ImplicitModel();
        model.setClassName("com.example.Foo");
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("some body text");
        model.addSubModel(new ImplicitModel()); // add a child

        Model duplicated = Model.duplicate(model);

        assertNotNull("duplicate must not return null", duplicated);
        assertTrue("duplicate must be an instance of ImplicitModel", duplicated instanceof ImplicitModel);
        assertNotSame("duplicate must be a different instance", model, duplicated);

        // Equality contract – the library’s equals should consider the state
        // we have set.  If it does not, the test will fail, signalling a
        // potential regression.
        assertEquals("Duplicated model should be equal to the original", model, duplicated);
        assertEquals("Hash codes of equal objects must match", model.hashCode(), duplicated.hashCode());

        // Verify that mutable collections are deep‑copied (modifying the copy
        // must not affect the original).
        ImplicitModel dupImplicit = (ImplicitModel) duplicated;
        dupImplicit.setClassName("com.example.Bar");
        assertNotEquals("Changing className on the copy must not affect original",
                model.getClassName(), dupImplicit.getClassName());

        // Sub‑model list must be a different list instance
        List<Model> originalSubs = model.getSubModels();
        List<Model> dupSubs = dupImplicit.getSubModels();
        assertNotSame("Sub‑model list must be a new list", originalSubs, dupSubs);
        assertEquals("Sub‑model count must be preserved", originalSubs.size(), dupSubs.size());
    }

    /**
     * Validate that {@code mirror} copies all relevant mutable state from a
     * source {@link Model} into the target {@link ImplicitModel}.
     */
    @Test
    public void testMirrorCopiesState() {
        // Source model with a variety of fields set
        ImplicitModel source = new ImplicitModel();
        source.setClassName("org.example.Source");
        source.setTag("sourceTag");
        source.setLineNumber(99);
        source.addText("source body");
        source.addSubModel(new ImplicitModel());

        // Target model starts empty
        TestableImplicitModel target = new TestableImplicitModel();
        target.publicMirror(source);

        // Verify that each field was copied
        assertEquals("className must be mirrored", source.getClassName(), target.getClassName());
        assertEquals("tag must be mirrored", source.getTag(), target.getTag());
        assertEquals("lineNumber must be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("body text must be mirrored", source.getBodyText(), target.getBodyText());

        // Sub‑models list must be a deep copy (different list instance)
        assertNotSame("Sub‑model list must be a new list after mirror",
                source.getSubModels(), target.getSubModels());
        assertEquals("Sub‑model count must be mirrored",
                source.getSubModels().size(), target.getSubModels().size());
    }

    /**
     * Ensure that calling {@code mirror} with {@code null} does not throw an
     * unexpected exception.  The expected behaviour (as per the library’s
     * contract) is to simply ignore the call.
     */
    @Test
    public void testMirrorWithNullDoesNotThrow() {
        TestableImplicitModel model = new TestableImplicitModel();
        // No exception should be thrown; if the implementation throws NPE,
        // the test will fail, highlighting a regression.
        model.publicMirror(null);
        // After mirroring with null, the model should remain in its default state.
        assertNull("className should remain null after mirroring null", model.getClassName());
        assertNull("tag should remain null after mirroring null", model.getTag());
        assertEquals("lineNumber should stay at default (0) after mirroring null",
                0, model.getLineNumber());
        assertTrue("sub‑model list should be empty after mirroring null",
                model.getSubModels().isEmpty());
    }

    /**
     * Verify the handling of the skip/handled flags inherited from {@link Model}.
     */
    @Test
    public void testSkipAndHandledFlags() {
        ImplicitModel model = new ImplicitModel();

        // Initial state – none of the flags should be set
        assertFalse("Initially not skipped", model.isSkipped());
        assertFalse("Initially not handled", model.isHandled());
        assertTrue("Initially unhandled", model.isUnhandled());

        // Mark as skipped and verify flags
        model.markAsSkipped();
        assertTrue("After markAsSkipped, isSkipped must be true", model.isSkipped());
        // Skipping does not imply handled
        assertFalse("After markAsSkipped, isHandled must still be false", model.isHandled());
        assertFalse("After markAsSkipped, isUnhandled must be false", model.isUnhandled());

        // Mark as handled and verify flags
        model.markAsHandled();
        assertTrue("After markAsHandled, isHandled must be true", model.isHandled());
        assertFalse("After markAsHandled, isUnhandled must be false", model.isUnhandled());

        // deepMarkAsSkipped should also set the flag on sub‑models
        ImplicitModel child = new ImplicitModel();
        model.addSubModel(child);
        model.deepMarkAsSkipped();

        assertTrue("Parent should be skipped after deepMarkAsSkipped", model.isSkipped());
        assertTrue("Child should be skipped after deepMarkAsSkipped", child.isSkipped());
    }

    /**
     * Basic sanity checks for {@code toString}, {@code equals} and {@code hashCode}
     * inherited from {@link Model}.  The exact format of {@code toString} is not
     * specified, so we only assert that it is non‑null and contains the class
     * name.
     */
    @Test
    public void testObjectContracts() {
        ImplicitModel modelA = new ImplicitModel();
        modelA.setClassName("A");
        modelA.setTag("tagA");

        ImplicitModel modelB = new ImplicitModel();
        modelB.setClassName("A");
        modelB.setTag("tagA");

        // Equality based on state
        assertEquals("Models with same state must be equal", modelA, modelB);
        assertEquals("Equal objects must have same hashCode", modelA.hashCode(), modelB.hashCode());

        // Reflexivity
        assertEquals("Model must be equal to itself", modelA, modelA);

        // Consistency with null
        assertNotEquals("Model must not be equal to null", modelA, null);

        // toString sanity
        String str = modelA.toString();
        assertNotNull("toString must not return null", str);
        assertThat("toString should contain class name", str, containsString(ImplicitModel.class.getSimpleName()));
    }

    /**
     * Verify that {@code idString()} returns a non‑null identifier that changes
     * when the model’s state changes.  This ensures that the identifier is
     * derived from mutable fields rather than being a constant.
     */
    @Test
    public void testIdStringReflectsState() {
        ImplicitModel model = new ImplicitModel();
        String idBefore = model.idString();
        assertNotNull("idString must be non‑null even for a fresh model", idBefore);

        model.setClassName("com.example.IdTest");
        String idAfter = model.idString();

        // The identifier should change after mutating state
        assertNotEquals("idString should change after state mutation", idBefore, idAfter);
    }
}
