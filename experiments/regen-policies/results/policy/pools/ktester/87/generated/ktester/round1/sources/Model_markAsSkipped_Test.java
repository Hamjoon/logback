package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import java.util.function.BiConsumer;
import java.util.function.Function;

@ExtendWith(MockitoExtension.class)
class Model_markAsSkipped_Test {

    /**
     * Instance under test, created fresh before each test method.
     */
    private Model model;

    /**
     * Helper holder for parameterized simple‑field tests.
     */
    private static class SimpleFieldScenario {

        final String fieldName;

        final Object initialValue;

        final BiConsumer<Model, Object> setter;

        final Function<Model, Object> getter;

        SimpleFieldScenario(String fieldName, Object initialValue, BiConsumer<Model, Object> setter, Function<Model, Object> getter) {
            this.fieldName = fieldName;
            this.initialValue = initialValue;
            this.setter = setter;
            this.getter = getter;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Given: a new, clean Model instance.
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clean up reference to help GC; not strictly necessary but keeps symmetry.
        model = null;
    }

    static Stream<SimpleFieldScenario> simpleFieldScenarios() {
        return Stream.of(new SimpleFieldScenario("tag", "myTag", // setter expects a String
        (m, v) -> m.setTag((String) v), Model::getTag), new SimpleFieldScenario("bodyText", "some body", // setter expects a String
        (m, v) -> m.addText((String) v), Model::getBodyText), new SimpleFieldScenario("lineNumber", 123, // setter expects an int
        (m, v) -> m.setLineNumber(((Number) v).intValue()), Model::getLineNumber));
    }

    @Test
    @DisplayName("markAsSkipped should set skipped flag to true")
    void testMarkAsSkippedSetsFlag() {
        // Precondition: freshly created model is not skipped.
        assertFalse(model.isSkipped(), "Model should not be skipped initially");
        // When: markAsSkipped is invoked.
        model.markAsSkipped();
        // Then: the skipped flag becomes true.
        assertTrue(model.isSkipped(), "Model should be marked as skipped");
    }

    @Test
    @DisplayName("markAsSkipped is idempotent")
    void testMarkAsSkippedIdempotent() {
        // When: markAsSkipped is called twice.
        model.markAsSkipped();
        model.markAsSkipped();
        // Then: the skipped flag remains true.
        assertTrue(model.isSkipped(), "Model should stay skipped after multiple calls");
    }

    @Test
    @DisplayName("deepMarkAsSkipped delegates to markAsSkipped")
    void testDeepMarkAsSkippedDelegates() {
        // When: deepMarkAsSkipped is called (it internally calls markAsSkipped).
        model.deepMarkAsSkipped();
        // Then: the skipped flag is true.
        assertTrue(model.isSkipped(), "deepMarkAsSkipped should mark the model as skipped");
    }

    @Test
    @DisplayName("Other state remains unchanged after marking as skipped")
    void testOtherStateUnaffected() {
        // Given: set some other properties.
        model.setTag("testTag");
        model.setLineNumber(42);
        model.addText("sample body");
        // When: markAsSkipped is invoked.
        model.markAsSkipped();
        // Then: only the skipped flag changes; other properties retain their values.
        assertEquals("testTag", model.getTag(), "Tag should remain unchanged");
        assertEquals(42, model.getLineNumber(), "Line number should remain unchanged");
        assertEquals("sample body", model.getBodyText(), "Body text should remain unchanged");
        assertTrue(model.isSkipped(), "Skipped flag should be true");
    }

    @Test
    @DisplayName("New Model is not skipped")
    void testDefaultNotSkipped() {
        assertFalse(model.isSkipped(), "A newly instantiated Model must report isSkipped() == false");
    }

    @Test
    @DisplayName("markAsSkipped does not affect handled flag when it was false")
    void testHandledUnchangedWhenInitiallyFalse() {
        assertFalse(model.isHandled(), "Precondition: model should not be handled");
        model.markAsSkipped();
        assertFalse(model.isHandled(), "markAsSkipped must not change handled flag when it was false");
    }

    @Test
    @DisplayName("markAsSkipped does not affect handled flag when it was true")
    void testHandledUnchangedWhenInitiallyTrue() {
        // set handled = true
        model.markAsHandled();
        assertTrue(model.isHandled(), "Precondition: model should be handled");
        model.markAsSkipped();
        assertTrue(model.isHandled(), "markAsSkipped must preserve handled flag when it was true");
        assertTrue(model.isSkipped(), "Skipped flag must be true after markAsSkipped even if handled was true");
    }

    @ParameterizedTest(name = "[{index}] {0} remains unchanged after markAsSkipped")
    @MethodSource("simpleFieldScenarios")
    void testSimpleFieldsUnaffected(SimpleFieldScenario scenario) {
        // Set the field using the provided setter.
        scenario.setter.accept(model, scenario.initialValue);
        // Verify pre‑condition.
        assertEquals(scenario.initialValue, scenario.getter.apply(model), () -> scenario.fieldName + " should be set correctly before markAsSkipped");
        // Act.
        model.markAsSkipped();
        // Assert that the field value is unchanged.
        assertEquals(scenario.initialValue, scenario.getter.apply(model), () -> scenario.fieldName + " must remain unchanged after markAsSkipped");
        // And the skipped flag is true.
        assertTrue(model.isSkipped(), "Skipped flag must be true after markAsSkipped");
    }

    @Test
    @DisplayName("Sub‑models keep their own skipped state when parent is marked as skipped")
    void testSubModelsSkippedStateUnaffected() {
        // Create child models (default: not skipped, not handled)
        Model child1 = new Model();
        Model child2 = new Model();
        // Add them to the parent.
        model.addSubModel(child1);
        model.addSubModel(child2);
        // Sanity check before action.
        assertFalse(child1.isSkipped(), "Child1 should start as not skipped");
        assertFalse(child2.isSkipped(), "Child2 should start as not skipped");
        // Act on parent.
        model.markAsSkipped();
        // Verify parent is skipped.
        assertTrue(model.isSkipped(), "Parent model must be skipped");
        // Children must remain unchanged.
        assertFalse(child1.isSkipped(), "Child1 skipped flag must stay false");
        assertFalse(child2.isSkipped(), "Child2 skipped flag must stay false");
    }

    @Test
    @DisplayName("Sub‑model handled flag is not impacted by parent.markAsSkipped()")
    void testSubModelHandledUnaffected() {
        // Prepare a child that is already handled.
        Model child = new Model();
        // set handled = true
        child.markAsHandled();
        assertTrue(child.isHandled(), "Precondition: child should be handled");
        // Add child to parent.
        model.addSubModel(child);
        // Act on parent.
        model.markAsSkipped();
        // Verify child's handled flag stays true.
        assertTrue(child.isHandled(), "Parent.markAsSkipped must not change child's handled flag");
        // Also ensure child's skipped flag is still false (no deep propagation).
        assertFalse(child.isSkipped(), "Child's skipped flag must remain false after parent.markAsSkipped");
    }

    @Test
    @DisplayName("markAsSkipped does not affect equals/hashCode contract")
    void testEqualsAndHashCodeUnaffectedBySkippedFlag() {
        Model other = new Model();
        // Both models are equal before skipping because all fields are default.
        assertEquals(model, other, "Two fresh models should be equal");
        assertEquals(model.hashCode(), other.hashCode(), "Hash codes of two fresh models should match");
        // Mark only one as skipped.
        model.markAsSkipped();
        // Equality should now be false (skipped is part of state).
        assertNotEquals(model, other, "Models should not be equal after one is marked as skipped");
        // Hash codes should differ as well.
        assertNotEquals(model.hashCode(), other.hashCode(), "Hash codes should differ after state change");
    }
}
