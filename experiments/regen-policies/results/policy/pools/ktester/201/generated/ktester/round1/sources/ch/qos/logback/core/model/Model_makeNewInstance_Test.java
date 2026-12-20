package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class Model_makeNewInstance_Test {

    private Model original;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance for each test and deliberately mutate it
        // so that we can verify the new instance does **not** inherit any state.
        original = new Model();
        original.setTag("originalTag");
        original.addText("original body");
        original.setLineNumber(42);
        original.markAsHandled();
        original.markAsSkipped();
        Model child = new Model();
        original.addSubModel(child);
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; not strictly necessary.
        original = null;
    }

    @Test
    void makeNewInstance_returnsDistinctModelWithDefaultState() {
        // when
        Model newInstance = original.makeNewInstance();
        // then
        assertNotNull(newInstance, "makeNewInstance() should not return null");
        assertNotSame(original, newInstance, "The new instance must be a different object");
        // Verify default state (basic properties)
        assertNull(newInstance.getTag(), "Tag should be null for a fresh Model");
        assertNull(newInstance.getBodyText(), "Body text should be null for a fresh Model");
        assertEquals(0, newInstance.getLineNumber(), "Line number should be 0 for a fresh Model");
        assertFalse(newInstance.isHandled(), "Handled flag should be false for a fresh Model");
        assertFalse(newInstance.isSkipped(), "Skipped flag should be false for a fresh Model");
        assertTrue(newInstance.getSubModels().isEmpty(), "Sub‑model list should be empty for a fresh Model");
    }

    @Test
    void makeNewInstance_doesNotShareMutableCollections() {
        // when
        Model newInstance = original.makeNewInstance();
        // then
        // Ensure the sub‑model list objects are distinct (no shared reference)
        assertNotSame(original.getSubModels(), newInstance.getSubModels(), "Sub‑model list should not be shared between instances");
        // Mutate the new instance's list and verify the original remains unchanged
        Model extra = new Model();
        newInstance.addSubModel(extra);
        assertEquals(1, newInstance.getSubModels().size(), "New instance should contain the added sub‑model");
        assertEquals(1, original.getSubModels().size(), "Original instance's sub‑model list must stay unchanged");
    }

    /**
     * Verify full isolation: after obtaining a new instance, further mutations
     * of the original model must not affect the new instance's state.
     */
    @Test
    void makeNewInstance_isolatedAfterOriginalMutation() {
        // when
        Model newInstance = original.makeNewInstance();
        // Mutate the original after the new instance has been created
        original.setTag("mutatedTag");
        original.addText("mutated body");
        original.setLineNumber(99);
        original.markAsHandled();
        original.markAsSkipped();
        Model anotherChild = new Model();
        original.addSubModel(anotherChild);
        // then – the new instance must still reflect default values
        assertNull(newInstance.getTag(), "New instance's tag must remain null");
        assertNull(newInstance.getBodyText(), "New instance's body text must remain null");
        assertEquals(0, newInstance.getLineNumber(), "New instance's line number must remain 0");
        assertFalse(newInstance.isHandled(), "New instance's handled flag must remain false");
        assertFalse(newInstance.isSkipped(), "New instance's skipped flag must remain false");
        assertTrue(newInstance.getSubModels().isEmpty(), "New instance's sub‑model list must remain empty");
    }
}
