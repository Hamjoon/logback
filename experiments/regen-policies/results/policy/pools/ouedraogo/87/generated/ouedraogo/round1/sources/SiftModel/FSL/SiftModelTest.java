package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.List;

/**
 * Comprehensive JUnit4 test suite for {@link SiftModel}.
 * The tests verify the behavior inherited from {@link Model}
 * as well as the overridden {@code makeNewInstance()} method.
 */
public class SiftModelTest {

    /**
     * Verify that {@code makeNewInstance()} creates a fresh {@link SiftModel}
     * instance that is not the same object as the caller.
     */
    @Test
    public void testMakeNewInstanceCreatesNewSiftModel() {
        SiftModel original = new SiftModel();
        SiftModel copy = original.makeNewInstance(); // protected, accessible because same package

        assertNotNull("makeNewInstance must not return null", copy);
        assertTrue("Returned instance must be a SiftModel", copy instanceof SiftModel);
        assertNotSame("Returned instance must be a different object", original, copy);
    }

    /**
     * Verify that {@link Model#duplicate(Model)} creates a deep copy
     * with the same logical state but a different identity.
     */
    @Test
    public void testDuplicateCreatesDeepCopy() {
        SiftModel source = new SiftModel();
        source.setTag("testTag");
        source.setLineNumber(42);
        source.addText("some body text");
        source.addSubModel(new SiftModel());

        Model dup = Model.duplicate(source);

        assertNotNull("Duplicate must not be null", dup);
        assertTrue("Duplicate must be a SiftModel", dup instanceof SiftModel);
        assertNotSame("Duplicate must be a different instance", source, dup);

        // Logical equality checks
        assertEquals("Tag should be copied", source.getTag(), dup.getTag());
        assertEquals("Line number should be copied", source.getLineNumber(), dup.getLineNumber());
        assertEquals("Body text should be copied", source.getBodyText(), dup.getBodyText());
        assertEquals("Sub‑model count should be copied", source.getSubModels().size(), dup.getSubModels().size());

        // The sub‑model itself must also be a different instance
        Model srcSub = source.getSubModels().get(0);
        Model dupSub = dup.getSubModels().get(0);
        assertNotSame("Sub‑model must be duplicated", srcSub, dupSub);
        assertEquals("Sub‑model class must be the same", srcSub.getClass(), dupSub.getClass());
    }

    /**
     * Verify that {@link Model#mirror(Model)} copies all mutable state
     * from the source model into the target model.
     */
    @Test
    public void testMirrorCopiesState() {
        SiftModel source = new SiftModel();
        source.setTag("mirrorTag");
        source.setLineNumber(99);
        source.addText("mirror body");
        source.addSubModel(new SiftModel());

        SiftModel target = new SiftModel(); // initially empty
        target.mirror(source);

        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());
        assertEquals("Sub‑model count should be mirrored", source.getSubModels().size(), target.getSubModels().size());

        // Ensure the sub‑model is a new instance, not the same reference
        Model srcSub = source.getSubModels().get(0);
        Model tgtSub = target.getSubModels().get(0);
        assertNotSame("Sub‑model should be a new instance after mirror", srcSub, tgtSub);
        assertEquals("Sub‑model class should be preserved", srcSub.getClass(), tgtSub.getClass());
    }

    /**
     * Test the skip/handled state transitions.
     */
    @Test
    public void testSkipAndHandledFlags() {
        SiftModel model = new SiftModel();

        // Initially neither skipped nor handled
        assertFalse("Initially not skipped", model.isSkipped());
        assertFalse("Initially not handled", model.isHandled());
        assertTrue("Initially unhandled", model.isUnhandled());

        // Mark as skipped
        model.markAsSkipped();
        assertTrue("Should be marked as skipped", model.isSkipped());
        assertFalse("Skipping does not imply handled", model.isHandled());
        assertFalse("Skipping removes unhandled flag", model.isUnhandled());

        // Reset and mark as handled
        model = new SiftModel(); // fresh instance
        model.markAsHandled();
        assertTrue("Should be marked as handled", model.isHandled());
        assertFalse("Handled model is not skipped", model.isSkipped());
        assertFalse("Handled model is not unhandled", model.isUnhandled());
    }

    /**
     * Verify that {@code deepMarkAsSkipped()} propagates the skipped flag
     * to all descendant sub‑models.
     */
    @Test
    public void testDeepMarkAsSkipped() {
        SiftModel root = new SiftModel();
        SiftModel child1 = new SiftModel();
        SiftModel child2 = new SiftModel();

        root.addSubModel(child1);
        child1.addSubModel(child2);

        // Only root is skipped initially
        root.deepMarkAsSkipped();

        assertTrue("Root should be skipped", root.isSkipped());
        assertTrue("First level child should be skipped", child1.isSkipped());
        assertTrue("Second level child should be skipped", child2.isSkipped());
    }

    /**
     * Test tag and line number getters/setters.
     */
    @Test
    public void testTagAndLineNumber() {
        SiftModel model = new SiftModel();

        model.setTag("myTag");
        assertEquals("Tag getter must return the value set", "myTag", model.getTag());

        model.setLineNumber(123);
        assertEquals("Line number getter must return the value set", 123, model.getLineNumber());
    }

    /**
     * Verify body‑text handling.
     */
    @Test
    public void testBodyTextHandling() {
        SiftModel model = new SiftModel();
        assertNull("Initially body text is null", model.getBodyText());

        model.addText("first");
        model.addText(" second");
        assertEquals("Body text should be concatenated", "first second", model.getBodyText());
    }

    /**
     * Ensure that sub‑model collection behaves as expected.
     */
    @Test
    public void testSubModelManagement() {
        SiftModel parent = new SiftModel();
        assertNotNull("Sub‑model list should never be null", parent.getSubModels());
        assertTrue("Initially sub‑model list should be empty", parent.getSubModels().isEmpty());

        SiftModel childA = new SiftModel();
        SiftModel childB = new SiftModel();

        parent.addSubModel(childA);
        parent.addSubModel(childB);

        List<Model> subs = parent.getSubModels();
        assertEquals("Two sub‑models should be present", 2, subs.size());
        assertSame("First sub‑model must be childA", childA, subs.get(0));
        assertSame("Second sub‑model must be childB", childB, subs.get(1));
    }

    /**
     * Basic sanity checks for {@code idString()}, {@code equals()}, {@code hashCode()}
     * and {@code toString()}.
     */
    @Test
    public void testUtilityMethods() {
        SiftModel a = new SiftModel();
        SiftModel b = new SiftModel();

        // idString should be non‑null and stable for a given instance
        String idA = a.idString();
        assertNotNull("idString must not be null", idA);
        assertEquals("idString must be stable", idA, a.idString());

        // Equality: a model equals itself, not equal to a different but empty instance
        assertTrue("Object must be equal to itself", a.equals(a));
        assertFalse("Two distinct empty models should not be equal", a.equals(b));

        // hashCode consistency
        int hashA = a.hashCode();
        assertEquals("hashCode must be consistent", hashA, a.hashCode());

        // toString should produce a non‑null, readable representation
        assertNotNull("toString must not return null", a.toString());
        assertTrue("toString should contain class name", a.toString().contains("SiftModel"));
    }
}
