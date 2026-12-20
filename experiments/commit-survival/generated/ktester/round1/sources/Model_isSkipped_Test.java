package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class Model_isSkipped_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Model instance before each test
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference to help GC; Model does not hold external resources
        model = null;
    }

    static Stream<Arguments> duplicateProvider() {
        return Stream.of(// original not skipped -> duplicate not skipped
        Arguments.of(false, false, "Original not skipped, duplicate must also be not skipped"), // original skipped -> duplicate must be skipped (contract as per test description)
        Arguments.of(true, true, "Original skipped, duplicate must retain skipped flag"));
    }

    @Test
    @DisplayName("isSkipped() should return false for a newly created Model")
    void testIsSkipped_DefaultFalse() {
        // given – a fresh Model (handled in @BeforeEach)
        // when
        boolean result = model.isSkipped();
        // then
        assertFalse(result, "A newly created Model must not be marked as skipped");
    }

    @Test
    @DisplayName("isSkipped() should return true after markAsSkipped() is invoked")
    void testIsSkipped_AfterMarkAsSkipped() {
        // given
        // public method that sets the internal 'skipped' flag
        model.markAsSkipped();
        // when
        boolean result = model.isSkipped();
        // then
        assertTrue(result, "Model should report skipped after markAsSkipped() is called");
    }

    @Test
    @DisplayName("isSkipped() should remain false after markAsHandled() is invoked")
    void testIsSkipped_AfterMarkAsHandled() {
        // given
        // this does not affect the 'skipped' flag
        model.markAsHandled();
        // when
        boolean result = model.isSkipped();
        // then
        assertFalse(result, "Marking a Model as handled must not change its skipped state");
    }

    @Test
    @DisplayName("isSkipped() should be false after resetting the Model for reuse")
    void testIsSkipped_AfterResetForReuse() {
        // given
        // set to true first
        model.markAsSkipped();
        assertTrue(model.isSkipped(), "Pre‑condition failed: model should be skipped before reset");
        // when
        // resets internal state, including 'skipped'
        model.resetForReuse();
        // then
        assertFalse(model.isSkipped(), "Model should not be skipped after resetForReuse()");
    }

    @Test
    @DisplayName("deepMarkAsSkipped() propagates to a direct sub‑model")
    void testDeepMarkAsSkipped_ChildIsSkipped() {
        // given
        Model child = new Model();
        // parent now has one child
        model.addSubModel(child);
        // when
        model.deepMarkAsSkipped();
        // then
        assertTrue(model.isSkipped(), "Parent must be marked as skipped after deepMarkAsSkipped()");
        assertTrue(child.isSkipped(), "Direct child must also be marked as skipped");
    }

    @Test
    @DisplayName("deepMarkAsSkipped() propagates through multiple hierarchy levels")
    void testDeepMarkAsSkipped_MultiLevelPropagation() {
        // given a three‑level hierarchy: grandParent → parent → child
        Model parent = new Model();
        Model child = new Model();
        parent.addSubModel(child);
        // 'model' is the grandparent
        model.addSubModel(parent);
        // when
        model.deepMarkAsSkipped();
        // then
        assertTrue(model.isSkipped(), "Grandparent should be skipped");
        assertTrue(parent.isSkipped(), "Parent should be skipped");
        assertTrue(child.isSkipped(), "Child should be skipped");
    }

    @Test
    @DisplayName("A parent marked as skipped via markAsSkipped() does NOT affect existing children")
    void testParentSkipDoesNotAffectChild() {
        // given
        Model child = new Model();
        model.addSubModel(child);
        // only the parent is marked
        model.markAsSkipped();
        // when
        boolean childSkipped = child.isSkipped();
        // then
        assertTrue(model.isSkipped(), "Parent is skipped");
        assertFalse(childSkipped, "Child must remain unskipped");
    }

    @Test
    @DisplayName("Adding a new sub‑model after deepMarkAsSkipped() starts with skipped == false")
    void testPostDeepSkipAddition_NewChildNotSkipped() {
        // given
        Model existing = new Model();
        model.addSubModel(existing);
        // marks existing sub‑model
        model.deepMarkAsSkipped();
        // when
        Model newChild = new Model();
        // add after deep skip
        model.addSubModel(newChild);
        // then
        assertTrue(existing.isSkipped(), "Existing child should stay skipped");
        assertFalse(newChild.isSkipped(), "Newly added child must start as not skipped");
    }

    @Test
    @DisplayName("resetForReuse() clears deep‑skip flags on both parent and children")
    void testResetClearsDeepSkipFlags() {
        // given a parent with a child, both deep‑skipped
        Model child = new Model();
        model.addSubModel(child);
        model.deepMarkAsSkipped();
        assertTrue(model.isSkipped() && child.isSkipped(), "Pre‑condition failed: both should be skipped");
        // when
        model.resetForReuse();
        // then
        assertFalse(model.isSkipped(), "Parent skip flag must be cleared after reset");
        assertFalse(child.isSkipped(), "Child skip flag must be cleared after reset");
    }

    @ParameterizedTest(name = "{index} => originalSkipped={0}, expectedDuplicateSkipped={1}")
    @MethodSource("duplicateProvider")
    @DisplayName("Model.duplicate() copies the skipped flag according to contract")
    void testDuplicateModelBehavior(boolean originalSkipped, boolean expectedDuplicateSkipped, String description) {
        // given
        if (originalSkipped) {
            model.markAsSkipped();
        }
        assertEquals(originalSkipped, model.isSkipped(), "Pre‑condition failed: original model skipped state mismatch");
        // when
        Model duplicate = Model.duplicate(model);
        // then
        assertNotNull(duplicate, "duplicate() must not return null");
        assertEquals(expectedDuplicateSkipped, duplicate.isSkipped(), description);
    }

    @Test
    @DisplayName("Handled flag does not influence skipped flag (default false)")
    void testHandledFlagIndependence_Default() {
        // given
        model.markAsHandled();
        // when
        boolean skipped = model.isSkipped();
        // then
        assertFalse(skipped, "Handled flag must not set skipped flag");
    }

    @Test
    @DisplayName("Handled flag does not prevent skipped flag from being true")
    void testHandledFlagIndependence_SkippedAfterHandled() {
        // given
        model.markAsHandled();
        model.markAsSkipped();
        // when
        boolean skipped = model.isSkipped();
        // then
        assertTrue(skipped, "Skipped flag must be true even if model was previously handled");
    }

    @Test
    @DisplayName("After resetForReuse(), deepMarkAsSkipped can be applied again correctly")
    void testResetThenDeepMarkAgain() {
        // given a parent with a child, deep‑skipped and then reset
        Model child = new Model();
        model.addSubModel(child);
        model.deepMarkAsSkipped();
        model.resetForReuse();
        // when we deep‑mark again
        model.deepMarkAsSkipped();
        // then both parent and child are skipped again
        assertTrue(model.isSkipped(), "Parent should be skipped after second deepMarkAsSkipped");
        assertTrue(child.isSkipped(), "Child should be skipped after second deepMarkAsSkipped");
    }
}