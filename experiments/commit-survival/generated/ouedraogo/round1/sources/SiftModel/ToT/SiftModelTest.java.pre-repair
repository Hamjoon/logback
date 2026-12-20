package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.List;

/**
 * JUnit‑4 test suite for {@link SiftModel}.
 *
 * <p>The suite focuses on the only concrete method declared in {@code SiftModel}
 * – {@code makeNewInstance()} – while also exercising a few behaviours
 * inherited from {@link Model} to ensure that the new instance behaves like a
 * freshly created model (e.g. default field values, equality semantics, etc.).
 *
 * <p>All objects are created through their public constructors or factory
 * methods; no mocking frameworks are used, in accordance with the constraints
 * of the exercise.
 */
public class SiftModelTest {

    /**
     * Verify that {@code makeNewInstance()} returns a new, non‑null instance
     * of {@code SiftModel} that is distinct from the caller.
     */
    @Test
    public void testMakeNewInstanceCreatesDistinctObject() {
        SiftModel original = new SiftModel();

        // invoke the protected method via reflection because it is not public
        SiftModel copy = (SiftModel) invokeMakeNewInstance(original);

        assertNotNull("makeNewInstance should never return null", copy);
        assertNotSame("The returned instance must be a different object", original, copy);
        assertTrue("The returned instance must be of type SiftModel", copy instanceof SiftModel);
    }

    /**
     * The freshly created instance must have all mutable state in its default
     * configuration (null tag, line number 0, empty sub‑model list, no body text,
     * and not marked as skipped or handled).
     */
    @Test
    public void testMakeNewInstanceHasDefaultState() {
        SiftModel original = new SiftModel();
        SiftModel copy = (SiftModel) invokeMakeNewInstance(original);

        // Default scalar fields
        assertNull("Tag should be null by default", copy.getTag());
        assertEquals("Line number should be 0 by default", 0, copy.getLineNumber());

        // Default collection fields
        List<Model> subModels = copy.getSubModels();
        assertNotNull("Sub‑model list should be non‑null", subModels);
        assertTrue("Sub‑model list should be empty for a new instance", subModels.isEmpty());

        // Text related fields
        assertNull("Body text should be null by default", copy.getBodyText());

        // State flags
        assertFalse("New instance must not be marked as skipped", copy.isSkipped());
        assertFalse("New instance must not be marked as handled", copy.isHandled());
        assertFalse("New instance must not be marked as unhandled", copy.isUnhandled());
    }

    /**
     * {@link Model#duplicate(Model)} should produce a deep copy that is equal
     * (according to {@code equals}) but not the same reference as the source.
     * This test confirms that {@code SiftModel} participates correctly in the
     * duplication mechanism provided by the superclass.
     */
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        SiftModel original = new SiftModel();
        original.setTag("sift-tag");
        original.setLineNumber(42);
        original.addText("sample body");
        original.markAsHandled();

        Model duplicate = Model.duplicate(original);

        assertNotNull("Duplicate must not be null", duplicate);
        assertTrue("Duplicate should be instance of SiftModel", duplicate instanceof SiftModel);
        assertNotSame("Duplicate must be a different object", original, duplicate);
        assertEquals("Duplicate should be equal to the original", original, duplicate);

        // Verify that mutable collections are indeed deep‑copied
        original.addSubModel(new SiftModel()); // mutate original after duplication
        assertEquals("Sub‑model count of duplicate must remain unchanged", 0, duplicate.getSubModels().size());
    }

    /**
     * Helper that uses reflection to invoke the protected {@code makeNewInstance()}
     * method on a {@link SiftModel} instance.
     *
     * @param instance the {@code SiftModel} on which to invoke the method
     * @return the newly created {@code Model}
     */
    private Model invokeMakeNewInstance(SiftModel instance) {
        try {
            java.lang.reflect.Method m = Model.class.getDeclaredMethod("makeNewInstance");
            m.setAccessible(true);
            return (Model) m.invoke(instance);
        } catch (Exception e) {
            throw new RuntimeException("Failed to invoke makeNewInstance via reflection", e);
        }
    }
}
