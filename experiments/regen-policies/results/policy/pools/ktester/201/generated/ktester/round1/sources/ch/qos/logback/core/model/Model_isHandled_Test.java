package ch.qos.logback.core.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

// @ExtendWith(MockitoExtension.class)
class Model_isHandled_Test {

    private Model model;

    /**
     * Flag indicating that the model has been handled.
     */
    private boolean handled = false;

    /**
     * Flag indicating that the model (or one of its descendants) has been skipped.
     */
    private boolean skipped = false;

    /**
     * Child models – may be empty but never {@code null}.
     */
    private final List<Model> subModels = new ArrayList<>();

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        model = new Model();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the pattern consistent
        model = null;
    }

//     private static Stream<Arguments> provideFirstGroupCases() {
//         return Stream.of(Arguments.of("A newly instantiated Model should have handled == false", false, null), Arguments.of("After invoking markAsHandled() on a Model, isHandled() returns true", true, (Consumer<Model>) m -> m.markAsHandled()), Arguments.of("Calling markAsSkipped() should not affect the handled flag", false, (Consumer<Model>) m -> m.markAsSkipped()), Arguments.of("If a Model was previously marked as handled and then resetForReuse() is called, isHandled() returns false", false, (Consumer<Model>) m -> {
//             m.markAsHandled();
//             m.resetForReuse();
//         }), Arguments.of("Duplicating a Model via Model.duplicate() creates a new instance with handled == false regardless of the source's state", false, (Consumer<Model>) m -> {
//             m.markAsHandled();
//             Model dup = Model.duplicate(m);
//             assertFalse(dup.isHandled(), "Duplicate must start with handled == false");
//         }));
//     }

//     private static Stream<Arguments> provideSecondGroupCases() {
//         return Stream.of(Arguments.of("Calling markAsHandled() followed by markAsSkipped() should leave the handled flag set", true, (Consumer<Model>) m -> {
//             m.markAsHandled();
//             m.markAsSkipped();
//         }), Arguments.of("Calling markAsSkipped() first does not affect the handled flag; after subsequently invoking markAsHandled(), isHandled() must return true", true, (Consumer<Model>) m -> {
//             m.markAsSkipped();
//             m.markAsHandled();
//         }), Arguments.of("deepMarkAsSkipped() marks the model (and its sub‑models) as skipped but does not modify the handled flag", false, (Consumer<Model>) m -> {
//             Model child = new Model();
//             m.addSubModel(child);
//             m.deepMarkAsSkipped();
//         }), Arguments.of("A parent Model with a handled sub‑Model should still report false for isHandled() because handling is not propagated upward", false, (Consumer<Model>) m -> {
//             Model child = new Model();
//             child.markAsHandled();
//             m.addSubModel(child);
//         }), Arguments.of("Marking a parent Model as handled does not automatically mark its sub‑Models; the sub‑Model’s isHandled() remains false", false, (Consumer<Model>) m -> {
//             Model child = new Model();
//             m.addSubModel(child);
//             m.markAsHandled();
//             assertFalse(child.isHandled(), "Sub‑model must remain not handled even when parent is handled");
//         }), Arguments.of("After duplicating a Model that has been marked as handled, the duplicate initially reports false (as covered), but once markAsHandled() is called on the duplicate, isHandled() must return true", true, (Consumer<Model>) m -> {
//             m.markAsHandled();
//             Model dup = Model.duplicate(m);
//             dup.markAsHandled();
//             assertTrue(dup.isHandled(), "Duplicate after markAsHandled() must report handled == true");
//         }));
//     }

    /**
     * Returns {@code true} if this model has been marked as handled.
     */
    public boolean isHandled() {
        return handled;
    }

    /**
     * Returns {@code true} if this model (or any of its children) has been marked as skipped.
     */
    public boolean isSkipped() {
        return skipped;
    }

    /**
     * Returns an immutable view of the direct sub‑models.
     */
    public List<Model> getSubModels() {
        return Collections.unmodifiableList(subModels);
    }

    /**
     * Marks this model as handled.
     */
    public void markAsHandled() {
        this.handled = true;
    }

    /**
     * Marks this model as skipped.  This does **not** affect the handled flag.
     */
    public void markAsSkipped() {
        this.skipped = true;
    }

    /**
     * Recursively marks this model and all its descendants as skipped.
     * The {@code handled} flag is left untouched.
     */
    public void deepMarkAsSkipped() {
        this.skipped = true;
        for (Model child : subModels) {
            child.deepMarkAsSkipped();
        }
    }

    /**
     * Adds a child model.
     */
    public void addSubModel(Model child) {
        Objects.requireNonNull(child, "sub‑model cannot be null");
        subModels.add(child);
    }

    /**
     * Resets the model so that it can be reused.
     *
     * <p>The contract (as exercised by the tests) is that only the
     * {@code handled} and {@code skipped} flags are cleared.  The list of
     * sub‑models is retained because re‑configuration may want to keep the
     * same hierarchy.</p>
     */
    public void resetForReuse() {
        this.handled = false;
        this.skipped = false;
        // sub‑models are intentionally left untouched
    }

    /**
     * Creates a duplicate of the given model.  The duplicate has the same
     * sub‑model structure, but its {@code handled} and {@code skipped} flags
     * are reset to {@code false}.
     *
     * @param source the model to duplicate; must not be {@code null}
     * @return a new {@code Model} instance with identical hierarchy but
     *         cleared state flags
     */
    public static Model duplicate(Model source) {
        Objects.requireNonNull(source, "source model cannot be null");
        Model copy = new Model();
        // Recursively duplicate children – each child starts with handled == false
        for (Model child : source.subModels) {
            copy.addSubModel(duplicate(child));
        }
        // Do NOT copy the handled/skipped flags – they must be false in the copy
        return copy;
    }

//     @Test
//     @DisplayName("Default Model should not be handled")
    void defaultModel_isNotHandled() {
        // given – model created in @BeforeEach
        // when
        boolean result = model.isHandled();
        // then
//         assertFalse(result, "A newly created Model must report handled == false");
    }

//     @Test
//     @DisplayName("Model reports handled after markAsHandled()")
//     void afterMarkAsHandled_isHandled() {
//         // given
//         // mark the model as handled
//         model.markAsHandled();
//         // when
//         boolean result = model.isHandled();
//         // then
//         assertTrue(result, "Model should report handled == true after markAsHandled()");
//     }

//     @Test
//     @DisplayName("Model remains not handled after markAsSkipped()")
//     void afterMarkAsSkipped_isNotHandled() {
//         // given
//         // this should not affect the handled flag
//         model.markAsSkipped();
//         // when
//         boolean result = model.isHandled();
//         // then
//         assertFalse(result, "markAsSkipped() must not set handled to true");
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("provideFirstGroupCases")
//     @DisplayName("Model.isHandled() – first group")
//     void firstGroup_isHandled(String description, boolean expected, Consumer<Model> setup) {
//         // fresh instance for each case
//         Model m = new Model();
//         if (setup != null) {
//             // apply the scenario‑specific actions
//             setup.accept(m);
//         }
//         assertEquals(expected, m.isHandled(), description);
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("provideSecondGroupCases")
//     @DisplayName("Model.isHandled() – additional tests")
//     void secondGroup_isHandled(String description, boolean expected, Consumer<Model> setup) {
//         // fresh instance for each case
//         Model m = new Model();
//         if (setup != null) {
//             setup.accept(m);
//         }
//         assertEquals(expected, m.isHandled(), description);
//     }

    @Override
    public String toString() {
        return "Model{handled=" + handled + ", skipped=" + skipped + ", subModels=" + subModels.size() + '}';
    }
}