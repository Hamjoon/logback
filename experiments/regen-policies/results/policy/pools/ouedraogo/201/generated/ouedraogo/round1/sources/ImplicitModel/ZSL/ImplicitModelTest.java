package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImplicitModelTest {

    /**
     * Verify that {@code makeNewInstance()} creates a fresh {@link ImplicitModel}
     * that is not the same instance and has default (null) state.
     */
    @Test
    public void testMakeNewInstanceCreatesNewImplicitModel() {
        ImplicitModel original = new ImplicitModel();
        original.setClassName("original.Class");
        original.setTag("originalTag");
        original.setLineNumber(42);

        ImplicitModel fresh = original.makeNewInstance();

        // Must be a distinct object
        assertNotSame("makeNewInstance should return a new instance", original, fresh);
        // Must be of the same concrete type
        assertTrue("Instance must be of type ImplicitModel", fresh instanceof ImplicitModel);
        // New instance should not inherit state from the original
        assertNull("Class name should be null in fresh instance", fresh.getClassName());
        assertNull("Tag should be null in fresh instance", fresh.getTag());
        assertEquals("Line number should be default (0) in fresh instance", 0, fresh.getLineNumber());
    }

    /**
     * The static {@code Model.duplicate(..)} method should produce an equal but
     * distinct copy of the supplied model. Changes to the original must not affect the copy.
     */
    @Test
    public void testDuplicateCreatesEqualButSeparateInstance() {
        ImplicitModel original = new ImplicitModel();
        original.setClassName("com.example.Foo");
        original.setTag("fooTag");
        original.setLineNumber(10);
        original.addText("some body text");
        original.markAsHandled();

        Model duplicate = Model.duplicate(original);

        // The duplicate should be an ImplicitModel (preserve concrete type)
        assertTrue("Duplicate should be instance of ImplicitModel", duplicate instanceof ImplicitModel);
        ImplicitModel copy = (ImplicitModel) duplicate;

        // Equality based on the contract of Model/ComponentModel
        assertEquals("Duplicate must be equal to original", original, copy);
        assertEquals("Hash codes must match for equal objects", original.hashCode(), copy.hashCode());

        // Ensure they are distinct objects
        assertNotSame("Duplicate must be a different instance", original, copy);

        // Mutate original and verify copy is unchanged
        original.setClassName("com.example.Bar");
        original.setTag("barTag");
        original.setLineNumber(99);
        original.addText("additional text");
        original.markAsSkipped();

        assertNotEquals("After mutation original should not equal copy", original, copy);
        assertEquals("Copy's class name should remain unchanged", "com.example.Foo", copy.getClassName());
        assertEquals("Copy's tag should remain unchanged", "fooTag", copy.getTag());
        assertEquals("Copy's line number should remain unchanged", 10, copy.getLineNumber());
        assertFalse("Copy should retain handled flag", copy.isSkipped());
    }

    /**
     * The {@code mirror(..)} method should copy all mutable state from the source
     * model into the target model.
     */
    @Test
    public void testMirrorCopiesProperties() {
        ImplicitModel source = new ImplicitModel();
        source.setClassName("source.Class");
        source.setTag("sourceTag");
        source.setLineNumber(7);
        source.addText("source body");
        source.markAsHandled();

        ImplicitModel target = new ImplicitModel();
        // Ensure target starts with different state
        target.setClassName("target.Class");
        target.setTag("targetTag");
        target.setLineNumber(99);
        target.addText("target body");
        target.markAsSkipped();

        // Perform the mirror operation
        target.mirror(source);

        // After mirroring, target should reflect source's state
        assertEquals("Class name should be mirrored", source.getClassName(), target.getClassName());
        assertEquals("Tag should be mirrored", source.getTag(), target.getTag());
        assertEquals("Line number should be mirrored", source.getLineNumber(), target.getLineNumber());
        assertEquals("Body text should be mirrored", source.getBodyText(), target.getBodyText());
        assertTrue("Handled flag should be mirrored", target.isHandled());
        assertFalse("Skipped flag should be mirrored", target.isSkipped());
    }

    /**
     * Verify the contract of {@code equals} and {@code hashCode} for {@link ImplicitModel}.
     */
    @Test
    public void testEqualsAndHashCode() {
        ImplicitModel a = new ImplicitModel();
        a.setClassName("same.Class");
        a.setTag("sameTag");
        a.setLineNumber(1);
        a.addText("text");

        ImplicitModel b = new ImplicitModel();
        b.setClassName("same.Class");
        b.setTag("sameTag");
        b.setLineNumber(1);
        b.addText("text");

        ImplicitModel c = new ImplicitModel();
        c.setClassName("different.Class"); // different state

        // Reflexive
        assertTrue("Object must be equal to itself", a.equals(a));
        // Symmetric
        assertTrue("a equals b", a.equals(b));
        assertTrue("b equals a", b.equals(a));
        // Transitive (a == b && b == a -> a == a already true)
        // Consistency with hashCode
        assertEquals("Equal objects must have same hashCode", a.hashCode(), b.hashCode());

        // Inequality
        assertFalse("a should not equal c (different class name)", a.equals(c));
        assertFalse("b should not equal c (different class name)", b.equals(c));

        // Null handling
        assertFalse("Object must not be equal to null", a.equals(null));

        // Different type handling
        assertFalse("Object must not be equal to unrelated type", a.equals("some string"));
    }

    /**
     * The {@code toString()} implementation should return a non‑null, non‑empty string
     * containing at least the class name or tag – we assert basic sanity.
     */
    @Test
    public void testToStringProvidesMeaningfulRepresentation() {
        ImplicitModel model = new ImplicitModel();
        model.setClassName("my.package.MyClass");
        model.setTag("myTag");
        String repr = model.toString();

        assertNotNull("toString must not return null", repr);
        assertThat("toString should contain the class name or tag", repr, anyOf(containsString("my.package.MyClass"), containsString("myTag")));
        assertFalse("toString should not be empty", repr.trim().isEmpty());
    }

    /**
     * Test the skip/handle lifecycle methods.
     */
    @Test
    public void testSkipAndHandleFlags() {
        ImplicitModel model = new ImplicitModel();

        // Initial state – neither handled nor skipped
        assertFalse("Initially model should not be handled", model.isHandled());
        assertFalse("Initially model should not be skipped", model.isSkipped());

        // Mark as handled
        model.markAsHandled();
        assertTrue("Model should be marked as handled", model.isHandled());
        assertFalse("Handled model should not be skipped", model.isSkipped());

        // Mark as skipped – should not affect handled flag
        model.markAsSkipped();
        assertTrue("Model should still be handled after skip", model.isHandled());
        assertTrue("Model should be marked as skipped", model.isSkipped());

        // deepMarkAsSkipped should also set skipped flag (behaviourally same for leaf)
        model.deepMarkAsSkipped();
        assertTrue("Model should remain skipped after deepMarkAsSkipped", model.isSkipped());
    }

    /**
     * Verify sub‑model management (add, retrieve, and independence of lists).
     */
    @Test
    public void testSubModelManagement() {
        ImplicitModel parent = new ImplicitModel();
        Model child1 = new Model();
        Model child2 = new Model();

        // Initially empty
        assertTrue("Parent should start with empty sub‑model list", parent.getSubModels().isEmpty());

        // Add sub‑models
        parent.addSubModel(child1);
        parent.addSubModel(child2);

        // Verify list content
        assertEquals("Parent should contain two sub‑models", 2, parent.getSubModels().size());
        assertThat("Sub‑model list should contain child1", parent.getSubModels(), hasItem(child1));
        assertThat("Sub‑model list should contain child2", parent.getSubModels(), hasItem(child2));

        // Ensure the list returned is a live view (modifications affect the parent)
        parent.getSubModels().remove(child1);
        assertEquals("After removal, list size should be one", 1, parent.getSubModels().size());
        assertFalse("child1 should no longer be present", parent.getSubModels().contains(child1));
    }

    /**
     * Verify that {@code idString()} returns a consistent identifier that changes
     * when the internal state changes (basic sanity check – not implementation specific).
     */
    @Test
    public void testIdStringChangesWithState() {
        ImplicitModel model = new ImplicitModel();
        String idBefore = model.idString();

        model.setClassName("com.example.SomeClass");
        String idAfterClass = model.idString();
        assertNotEquals("idString should change after setting class name", idBefore, idAfterClass);

        model.setTag("someTag");
        String idAfterTag = model.idString();
        assertNotEquals("idString should change after setting tag", idAfterClass, idAfterTag);
    }
}
