package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import java.util.ArrayList;

@ExtendWith(MockitoExtension.class)
class Model_makeNewInstance_Test {

    /**
     * A concrete subclass that exposes the protected {@code makeNewInstance}
     * method for testing purposes.
     */
    static class TestableModel extends Model {

        Model invokeMakeNewInstance() {
            return super.makeNewInstance();
        }
    }

    @Test
    void makeNewInstance_returnsDistinctModelInstance() {
        // given
        TestableModel original = new TestableModel();
        original.setTag("originalTag");
        original.setLineNumber(42);
        original.addText("some text");
        // change state to ensure copy is fresh
        original.markAsHandled();
        // likewise
        original.markAsSkipped();
        // when
        Model copy = original.invokeMakeNewInstance();
        // then
        assertNotNull(copy, "makeNewInstance should never return null");
        assertNotSame(original, copy, "makeNewInstance should return a new instance, not the same object");
        assertTrue(copy instanceof Model, "Returned object must be an instance of Model");
        // Verify that all fields are at their default values
        assertFalse(copy.isHandled(), "New instance should not be marked as handled");
        assertFalse(copy.isSkipped(), "New instance should not be marked as skipped");
        assertNull(copy.getTag(), "Tag of a fresh instance should be null");
        assertNull(copy.getBodyText(), "Body text of a fresh instance should be null");
        assertEquals(0, copy.getLineNumber(), "Line number of a fresh instance should be 0");
        List<Model> subModels = copy.getSubModels();
        assertNotNull(subModels, "Sub‑model list should be non‑null");
        assertTrue(subModels.isEmpty(), "Sub‑model list of a fresh instance should be empty");
    }

    @Test
    void duplicate_usesMakeNewInstanceInternally() {
        // given
        TestableModel source = new TestableModel();
        source.setTag("srcTag");
        source.setLineNumber(7);
        source.addText("src text");
        // when
        Model duplicated = Model.duplicate(source);
        // then
        assertNotNull(duplicated, "duplicate should not return null");
        assertNotSame(source, duplicated, "duplicate must return a different instance");
        // The duplicated instance should have the same observable state as the source
        // (the duplicate method is assumed to copy relevant fields; we only verify that
        // the instance was created via makeNewInstance, which yields a fresh Model).
        assertEquals(source.getTag(), duplicated.getTag(), "Tag should be copied");
        assertEquals(source.getLineNumber(), duplicated.getLineNumber(), "Line number should be copied");
        assertEquals(source.getBodyText(), duplicated.getBodyText(), "Body text should be copied");
        // Sub‑models are copied as a new list (shallow copy of elements)
        assertNotSame(source.getSubModels(), duplicated.getSubModels(), "Sub‑model list should be a different list instance");
    }

    @Test
    void makeNewInstance_ignoresAllMutationsOnOriginal() {
        // given: mutate every mutable field of the original model
        TestableModel original = new TestableModel();
        original.setTag("mutatedTag");
        original.setLineNumber(123);
        original.addText("mutated body");
        original.markAsHandled();
        original.markAsSkipped();
        // add a sub‑model to ensure collection state is also mutated
        Model child = new Model();
        child.setTag("child");
        original.addSubModel(child);
        // when
        Model fresh = original.invokeMakeNewInstance();
        // then: fresh instance must be in its pristine default state
        assertNotNull(fresh);
        assertNotSame(original, fresh);
        assertFalse(fresh.isHandled(), "Fresh instance must not be handled");
        assertFalse(fresh.isSkipped(), "Fresh instance must not be skipped");
        assertNull(fresh.getTag(), "Tag must be null");
        assertNull(fresh.getBodyText(), "Body text must be null");
        assertEquals(0, fresh.getLineNumber(), "Line number must be 0");
        assertTrue(fresh.getSubModels().isEmpty(), "Sub‑model list must be empty");
    }

    @Test
    void makeNewInstance_resetsNegativeLineNumber() {
        // given
        TestableModel original = new TestableModel();
        // deliberately invalid negative value
        original.setLineNumber(-999);
        // when
        Model fresh = original.invokeMakeNewInstance();
        // then
        assertEquals(0, fresh.getLineNumber(), "A freshly created instance must have lineNumber reset to the default 0");
    }

    @Test
    void makeNewInstance_returnsEmptySubModelListEvenWhenOriginalHasMany() {
        // given: populate original with a sizeable collection of sub‑models
        TestableModel original = new TestableModel();
        for (int i = 0; i < 10; i++) {
            Model child = new Model();
            child.setTag("child-" + i);
            original.addSubModel(child);
        }
        assertEquals(10, original.getSubModels().size(), "Pre‑condition: original must contain 10 sub‑models");
        // when
        Model fresh = original.invokeMakeNewInstance();
        // then
        List<Model> freshSubs = fresh.getSubModels();
        assertNotNull(freshSubs, "Sub‑model list must never be null");
        assertTrue(freshSubs.isEmpty(), "Fresh instance must start with an empty sub‑model list");
    }

    @Test
    void makeNewInstance_multipleCallsYieldDistinctObjects() {
        // given
        TestableModel original = new TestableModel();
        // when
        Model first = original.invokeMakeNewInstance();
        Model second = original.invokeMakeNewInstance();
        // then
        assertNotSame(first, second, "Two consecutive calls must return different instances");
        // also verify each instance is in default state
        assertFalse(first.isHandled());
        assertFalse(second.isHandled());
        assertTrue(first.getSubModels().isEmpty());
        assertTrue(second.getSubModels().isEmpty());
    }

    @Test
    void makeNewInstance_ignoresHandledAndSkippedFlags() {
        // given: mark the original as both handled and skipped
        TestableModel original = new TestableModel();
        original.markAsHandled();
        original.markAsSkipped();
        // when
        Model fresh = original.invokeMakeNewInstance();
        // then
        assertFalse(fresh.isHandled(), "Fresh instance must not retain handled flag");
        assertFalse(fresh.isSkipped(), "Fresh instance must not retain skipped flag");
    }

    @Test
    void makeNewInstance_isUnaffectedByResetForReuse() {
        // given: reset the original model (which clears its internal state)
        TestableModel original = new TestableModel();
        original.setTag("toBeReset");
        original.setLineNumber(55);
        original.addText("reset body");
        original.addSubModel(new Model());
        // clear internal state
        original.resetForReuse();
        // when
        Model fresh = original.invokeMakeNewInstance();
        // then: fresh instance must still be a pristine new object
        assertNotNull(fresh);
        assertFalse(fresh.isHandled());
        assertFalse(fresh.isSkipped());
        assertNull(fresh.getTag());
        assertNull(fresh.getBodyText());
        assertEquals(0, fresh.getLineNumber());
        assertTrue(fresh.getSubModels().isEmpty(), "Sub‑model list of a fresh instance must be empty even after resetForReuse on the source");
    }
}
