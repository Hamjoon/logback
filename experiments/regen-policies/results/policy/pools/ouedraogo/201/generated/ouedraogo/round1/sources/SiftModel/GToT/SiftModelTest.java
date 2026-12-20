package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.lang.reflect.Method;
import java.util.List;

/**
 * JUnit‑4 test suite for {@link SiftModel}.
 *
 * The tests cover:
 *   • All public (inherited) methods that are relevant for SiftModel.
 *   • The protected {@code makeNewInstance()} override.
 *   • Typical usage, edge‑case handling and expected exceptions.
 *
 * No external mocking frameworks are used – real objects are created
 * via the public constructors and factory methods supplied by the
 * {@code Model} hierarchy.
 */
public class SiftModelTest {

    /**
     * Helper that creates a fresh {@link SiftModel} with a few
     * properties set.  Used by several tests.
     */
    private SiftModel createPopulatedModel() {
        SiftModel model = new SiftModel();
        model.setTag("sift");
        model.setLineNumber(42);
        model.addText("body text");
        // add a simple sub‑model (another SiftModel)
        model.addSubModel(new SiftModel());
        return model;
    }

    // -----------------------------------------------------------------
    // 1.  Test the protected makeNewInstance() override
    // -----------------------------------------------------------------
    @Test
    public void testMakeNewInstanceCreatesNewSiftModel() throws Exception {
        SiftModel original = new SiftModel();

        // Access the protected method via reflection
        Method makeNewInstance = SiftModel.class.getDeclaredMethod("makeNewInstance");
        makeNewInstance.setAccessible(true);

        Model newInstance = (Model) makeNewInstance.invoke(original);

        assertNotNull("makeNewInstance should not return null", newInstance);
        assertTrue("Returned instance must be a SiftModel",
                newInstance instanceof SiftModel);
        assertNotSame("Returned instance must be a different object", original, newInstance);
    }

    // -----------------------------------------------------------------
    // 2.  Basic functionality – getters / setters, sub‑model handling
    // -----------------------------------------------------------------
    @Test
    public void testBasicProperties() {
        SiftModel model = new SiftModel();

        // tag handling
        model.setTag("myTag");
        assertEquals("Tag should be stored correctly", "myTag", model.getTag());

        // line number handling
        model.setLineNumber(10);
        assertEquals("Line number should be stored correctly", 10, model.getLineNumber());

        // body text handling
        model.addText("some text");
        assertEquals("Body text should be concatenated correctly", "some text", model.getBodyText());

        // sub‑model handling
        SiftModel child = new SiftModel();
        model.addSubModel(child);
        List<Model> subs = model.getSubModels();
        assertThat("Sub‑model list should contain the added child", subs, hasItem(child));
        assertEquals("Exactly one sub‑model should be present", 1, subs.size());
    }

    // -----------------------------------------------------------------
    // 3.  Duplicate – deep copy semantics
    // -----------------------------------------------------------------
    @Test
    public void testDuplicateCreatesDeepCopy() {
        SiftModel original = createPopulatedModel();

        Model copy = Model.duplicate(original);
        assertNotNull("duplicate should not return null for a non‑null argument", copy);
        assertTrue("duplicate should return a SiftModel instance", copy instanceof SiftModel);
        SiftModel dup = (SiftModel) copy;

        // same simple properties
        assertEquals(original.getTag(), dup.getTag());
        assertEquals(original.getLineNumber(), dup.getLineNumber());
        assertEquals(original.getBodyText(), dup.getBodyText());

        // sub‑model list must be a different list instance but contain equivalent elements
        assertNotSame("Sub‑model list should be a new list", original.getSubModels(), dup.getSubModels());
        assertEquals("Sub‑model count must be the same", original.getSubModels().size(),
                dup.getSubModels().size());

        // each sub‑model should also be a distinct object (deep copy)
        for (int i = 0; i < original.getSubModels().size(); i++) {
            Model origSub = original.getSubModels().get(i);
            Model dupSub = dup.getSubModels().get(i);
            assertNotSame("Sub‑model objects must be distinct", origSub, dupSub);
            // For this simple hierarchy, sub‑models are also SiftModel instances,
            // and their fields are at default values (no further nesting).
            assertEquals(origSub.getTag(), dupSub.getTag());
        }

        // the duplicated model must not be the same reference
        assertNotSame("Duplicate must be a different instance", original, dup);
    }

    @Test
    public void testDuplicateWithNullArgumentReturnsNull() {
        Model result = Model.duplicate(null);
        assertNull("duplicate(null) should return null", result);
    }

    // -----------------------------------------------------------------
    // 4.  Edge‑case & exception handling
    // -----------------------------------------------------------------
    @Test
    public void testSetTagAcceptsNull() {
        SiftModel model = new SiftModel();
        model.setTag(null);
        assertNull("Tag may be set to null", model.getTag());
    }

    @Test
    public void testSetLineNumberAcceptsNegative() {
        SiftModel model = new SiftModel();
        model.setLineNumber(-5);
        assertEquals("Negative line numbers are allowed (no validation in Model)", -5,
                model.getLineNumber());
    }

    @Test(expected = NullPointerException.class)
    public void testAddSubModelRejectsNull() {
        SiftModel model = new SiftModel();
        model.addSubModel(null); // expected to throw NPE according to typical collection contracts
    }

    @Test
    public void testMarkAndSkipFlags() {
        SiftModel model = new SiftModel();

        // Initially not skipped / not handled
        assertFalse(model.isSkipped());
        assertFalse(model.isHandled());

        // Mark as skipped
        model.markAsSkipped();
        assertTrue("Model should be marked as skipped", model.isSkipped());

        // Deep mark as skipped (no sub‑models yet, but should still be true)
        model.deepMarkAsSkipped();
        assertTrue("deepMarkAsSkipped should keep the skipped flag true", model.isSkipped());

        // Handled flag
        model.markAsHandled();
        assertTrue("Model should be marked as handled", model.isHandled());
        assertTrue("Handled model is also considered handled", model.isHandled());
    }

    @Test
    public void testIdStringConsistency() {
        SiftModel model = new SiftModel();
        model.setTag("sift");
        model.setLineNumber(7);
        String id = model.idString();

        // The exact format of idString is defined in Model – we only assert that it contains
        // the tag and line number we set.
        assertThat(id, allOf(containsString("sift"), containsString("7")));
    }
}
