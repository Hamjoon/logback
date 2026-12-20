package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.function.Consumer;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class Model_isHandled_Test {

    private Model model;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        model = new Model();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        model = null;
    }

    private static Stream<Arguments> provideFirstGroupCases() {
        return Stream.of(// case already covered by defaultModel_isNotHandled – kept for completeness
        Arguments.of("A newly instantiated Model should have handled == false", false, null), // case already covered by afterMarkAsHandled_isHandled – kept for completeness
        Arguments.of("After invoking markAsHandled() on a Model, isHandled() returns true", true, (Consumer<Model>) m -> m.markAsHandled()), // case already covered by afterMarkAsSkipped_isNotHandled – kept for completeness
        Arguments.of("Calling markAsSkipped() should not affect the handled flag", false, (Consumer<Model>) m -> m.markAsSkipped()), // new case: resetForReuse clears the handled flag
        Arguments.of("If a Model was previously marked as handled and then resetForReuse() is called, isHandled() returns false", false, (Consumer<Model>) m -> {
            m.markAsHandled();
            m.resetForReuse();
        }), // new case: duplicate always creates a Model with handled == false
        Arguments.of("Duplicating a Model via Model.duplicate() creates a new instance with handled == false regardless of the source's state", false, (Consumer<Model>) m -> {
            m.markAsHandled();
            Model dup = Model.duplicate(m);
            assertFalse(dup.isHandled(), "Duplicate must start with handled == false");
        }));
    }

    private static Stream<Arguments> provideSecondGroupCases() {
        return Stream.of(// 1. markAsHandled() then markAsSkipped() – handled stays true
        Arguments.of("Calling markAsHandled() followed by markAsSkipped() should leave the handled flag set", true, (Consumer<Model>) m -> {
            m.markAsHandled();
            m.markAsSkipped();
        }), // 2. markAsSkipped() first, then markAsHandled()
        Arguments.of("Calling markAsSkipped() first does not affect the handled flag; after subsequently invoking markAsHandled(), isHandled() must return true", true, (Consumer<Model>) m -> {
            m.markAsSkipped();
            m.markAsHandled();
        }), // 3. deepMarkAsSkipped() does not modify handled flag
        Arguments.of("deepMarkAsSkipped() marks the model (and its sub‑models) as skipped but does not modify the handled flag", false, (Consumer<Model>) m -> {
            Model child = new Model();
            m.addSubModel(child);
            m.deepMarkAsSkipped();
        }), // 4. parent with handled sub‑model still reports false
        Arguments.of("A parent Model with a handled sub‑Model should still report false for isHandled() because handling is not propagated upward", false, (Consumer<Model>) m -> {
            Model child = new Model();
            child.markAsHandled();
            m.addSubModel(child);
        }), // 5. marking parent handled does not affect sub‑model
        Arguments.of("Marking a parent Model as handled does not automatically mark its sub‑Models; the sub‑Model’s isHandled() remains false", false, (Consumer<Model>) m -> {
            Model child = new Model();
            m.addSubModel(child);
            m.markAsHandled();
            assertFalse(child.isHandled(), "Sub‑model must remain not handled even when parent is handled");
        }), // 6. duplicate then markAsHandled on duplicate
        Arguments.of("After duplicating a Model that has been marked as handled, the duplicate initially reports false (as covered), but once markAsHandled() is called on the duplicate, isHandled() must return true", true, (Consumer<Model>) m -> {
            m.markAsHandled();
            Model dup = Model.duplicate(m);
            dup.markAsHandled();
            assertTrue(dup.isHandled(), "Duplicate after markAsHandled() must report handled == true");
        }));
    }

    @Test
    @DisplayName("Default Model should not be handled")
    void defaultModel_isNotHandled() {
        // given – model created in @BeforeEach
        // when
        boolean result = model.isHandled();
        // then
        assertFalse(result, "A newly created Model must report handled == false");
    }

    @Test
    @DisplayName("Model reports handled after markAsHandled()")
    void afterMarkAsHandled_isHandled() {
        // given
        // mark the model as handled
        model.markAsHandled();
        // when
        boolean result = model.isHandled();
        // then
        assertTrue(result, "Model should report handled == true after markAsHandled()");
    }

    @Test
    @DisplayName("Model remains not handled after markAsSkipped()")
    void afterMarkAsSkipped_isNotHandled() {
        // given
        // this should not affect the handled flag
        model.markAsSkipped();
        // when
        boolean result = model.isHandled();
        // then
        assertFalse(result, "markAsSkipped() must not set handled to true");
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideFirstGroupCases")
    @DisplayName("Model.isHandled() – first group")
    void firstGroup_isHandled(String description, boolean expected, Consumer<Model> setup) {
        // fresh instance for each case
        Model m = new Model();
        if (setup != null) {
            // apply the scenario‑specific actions
            setup.accept(m);
        }
        assertEquals(expected, m.isHandled(), description);
    }

    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideSecondGroupCases")
    @DisplayName("Model.isHandled() – additional tests")
    void secondGroup_isHandled(String description, boolean expected, Consumer<Model> setup) {
        // fresh instance for each case
        Model m = new Model();
        if (setup != null) {
            setup.accept(m);
        }
        assertEquals(expected, m.isHandled(), description);
    }
}
