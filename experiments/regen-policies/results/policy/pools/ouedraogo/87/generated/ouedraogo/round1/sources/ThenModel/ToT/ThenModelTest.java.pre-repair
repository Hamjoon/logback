package ch.qos.logback.core.model.conditional;

import ch.qos.logback.core.model.Model;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.*;

public class ThenModelTest {

    /**
     * Verify that the protected {@code makeNewInstance} method creates a fresh {@link ThenModel}
     * instance that is not the same object as the caller and is of the correct type.
     */
    @Test
    public void testMakeNewInstanceCreatesNewThenModel() throws Exception {
        ThenModel original = new ThenModel();

        // Use reflection to access the protected method
        java.lang.reflect.Method method = Model.class.getDeclaredMethod("makeNewInstance");
        method.setAccessible(true);
        Model newInstance = (Model) method.invoke(original);

        assertNotNull("makeNewInstance must not return null", newInstance);
        assertTrue("Returned instance must be a ThenModel", newInstance instanceof ThenModel);
        assertNotSame("Returned instance must be a different object", original, newInstance);
    }

    /**
     * The {@code duplicate} static method should produce a deep copy of a model.
     * For {@link ThenModel} we verify that the duplicate is equal (according to {@code equals})
     * but not the same reference, and that mutable fields are copied correctly.
     */
    @Test
    public void testDuplicateCreatesEqualButDistinctInstance() {
        ThenModel original = new ThenModel();
        original.setTag("testTag");
        original.setLineNumber(42);
        original.addText("some body text");
        Model sub = new ThenModel();
        sub.setTag("subTag");
        original.addSubModel(sub);

        Model copy = Model.duplicate(original);

        assertNotNull(copy);
        assertTrue(copy instanceof ThenModel);
        assertNotSame("duplicate must return a new object", original, copy);
        assertEquals("Tag must be copied", original.getTag(), copy.getTag());
        assertEquals("Line number must be copied", original.getLineNumber(), copy.getLineNumber());
        assertEquals("Body text must be copied", original.getBodyText(), copy.getBodyText());

        // Sub‑model list must be a different list but contain equal elements
        List<Model> originalSubs = original.getSubModels();
        List<Model> copySubs = copy.getSubModels();
        assertNotSame("Sub‑model list must be a new list", originalSubs, copySubs);
        assertEquals("Sub‑model count must be equal", originalSubs.size(), copySubs.size());
        assertEquals("Sub‑model content must be equal", originalSubs.get(0), copySubs.get(0));
        assertNotSame("Sub‑model element must be a copy, not the same instance",
                originalSubs.get(0), copySubs.get(0));
    }

    /**
     * Verify that {@code mirror} copies the state of another model into this one.
     * After mirroring, the two objects should be equal but remain distinct instances.
     */
    @Test
    public void testMirrorCopiesAllRelevantFields() {
        ThenModel source = new ThenModel();
        source.setTag("sourceTag");
        source.setLineNumber(99);
        source.addText("source body");
        ThenModel sub = new ThenModel();
        sub.setTag("subSource");
        source.addSubModel(sub);

        ThenModel target = new ThenModel();
        // ensure target starts with different values
        target.setTag("different");
        target.setLineNumber(0);
        target.addText("different body");

        // perform mirroring
        target.mirror(source);

        assertEquals("Tag must be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number must be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text must be mirrored", source.getBodyText(), target.getBodyText());

        // sub‑models must be mirrored (deep copy)
        assertEquals("Sub‑model count must match after mirroring",
                source.getSubModels().size(), target.getSubModels().size());
        Model mirroredSub = target.getSubModels().get(0);
        Model originalSub = source.getSubModels().get(0);
        assertEquals("Sub‑model tag must be mirrored", originalSub.getTag(), mirroredSub.getTag());
        assertNotSame("Mirrored sub‑model must be a new instance", originalSub, mirroredSub);
    }

    /**
     * Test the handling / skipped state transition methods.
     */
    @Test
    public void testHandlingAndSkippingFlags() {
        ThenModel model = new ThenModel();

        // initially neither handled nor skipped
        assertFalse("Initially not handled", model.isHandled());
        assertFalse("Initially not skipped", model.isSkipped());

        // mark as handled
        model.markAsHandled();
        assertTrue("Should be handled after markAsHandled", model.isHandled());
        assertFalse("Should still be not skipped", model.isSkipped());

        // mark as skipped (should not affect handled flag)
        model.markAsSkipped();
        assertTrue("Should be skipped after markAsSkipped", model.isSkipped());
        assertTrue("Handled flag must stay true after skipping", model.isHandled());

        // deepMarkAsSkipped should also set skipped flag (no hierarchy here, just ensure no exception)
        model.deepMarkAsSkipped();
        assertTrue("deepMarkAsSkipped must keep skipped true", model.isSkipped());
    }

    /**
     * Verify that adding multiple sub‑models works and that the list returned by {@code getSubModels}
     * reflects the insertion order.
     */
    @Test
    public void testAddAndRetrieveSubModels() {
        ThenModel parent = new ThenModel();

        ThenModel child1 = new ThenModel();
        child1.setTag("first");
        ThenModel child2 = new ThenModel();
        child2.setTag("second");

        parent.addSubModel(child1);
        parent.addSubModel(child2);

        List<Model> subs = parent.getSubModels();
        assertEquals("Two sub‑models must be present", 2, subs.size());
        assertSame("First sub‑model must be child1", child1, subs.get(0));
        assertSame("Second sub‑model must be child2", child2, subs.get(1));
    }

    /**
     * Test that body text handling works correctly when adding multiple pieces of text.
     */
    @Test
    public void testBodyTextAggregation() {
        ThenModel model = new ThenModel();

        model.addText("Hello");
        model.addText(", ");
        model.addText("world!");

        assertEquals("Aggregated body text must match", "Hello, world!", model.getBodyText());
    }

    /**
     * Verify that {@code idString} returns a non‑null, non‑empty string that contains the class name.
     * The exact format is not specified, but we can assert basic properties.
     */
    @Test
    public void testIdStringNonNullAndContainsClassName() {
        ThenModel model = new ThenModel();
        String id = model.idString();

        assertNotNull("idString must not be null", id);
        assertFalse("idString must not be empty", id.trim().isEmpty());
        assertTrue("idString should contain class name", id.contains(ThenModel.class.getSimpleName()));
    }

    /**
     * Ensure that {@code equals} and {@code hashCode} are consistent:
     * two equal objects must have the same hash code.
     */
    @Test
    public void testEqualsAndHashCodeContract() {
        ThenModel a = new ThenModel();
        a.setTag("same");
        a.setLineNumber(10);
        a.addText("text");

        ThenModel b = new ThenModel();
        b.setTag("same");
        b.setLineNumber(10);
        b.addText("text");

        // they should be equal according to the overridden equals (inherited from Model)
        assertEquals("Objects with same state must be equal", a, b);
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // modify b and verify inequality
        b.setTag("different");
        assertNotEquals("Objects with different state must not be equal", a, b);
    }

    /**
     * Test that {@code toString} returns a non‑null string containing the tag (if set).
     */
    @Test
    public void testToStringContainsTag() {
        ThenModel model = new ThenModel();
        model.setTag("myTag");
        String str = model.toString();

        assertNotNull("toString must not return null", str);
        assertTrue("toString should contain the tag", str.contains("myTag"));
    }

    /**
     * Edge case: attempt to duplicate a {@code null} reference.
     * According to the contract of {@code Model.duplicate}, a {@code NullPointerException}
     * is expected when the argument is {@code null}.
     */
    @Test(expected = NullPointerException.class)
    public void testDuplicateNullThrowsNPE() {
        Model.duplicate(null);
    }
}
