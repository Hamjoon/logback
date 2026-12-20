package ch.qos.logback.core.model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

// @ExtendWith(MockitoExtension.class)
class Model_isHandled_Test {

    private Model model;

    /**
     *  Flag indicating that the model has been handled.
     * //import ch.qos.logback.core.util.StatusPrinter;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.junit.jupiter.api.extension.ExtendWith;
     * import org.junit.jupiter.params.provider.MethodSource
     * import org.junit.jupiter.api.AfterEach;
     * import org.junit.jupiter.api.*;
     * import org.junit.jupiter.params.ParameterizedTest;
     * import org.junit.jupiter.api.BeforeEach;
     * import org.mockito.junit.jupiter.MockitoExtension;
     * import org.junit.jupiter.api.Test;
     * import java.util.stream.Stream;
     */
    private boolean handled;

    /**
     * Flag indicating that the model has been skipped.
     */
    private boolean skipped;

    /**
     * Create a fresh {@link Model} instance before each test.
     */
    @BeforeEach
    void setupBeforeEach() {
        model = new Model();
    }

    /**
     * Clear the reference after each test to help the garbage collector.
     */
    @AfterEach
    void teardownAfterEach() {
        model = null;
    }

    /**
     * Provides the combinations for {@link #duplicateShouldRetainHandledState(boolean, boolean)}.
     */
    private static Stream<org.junit.jupiter.params.provider.Arguments> duplicateProvider() {
        return Stream.of(Arguments.of(true, true), Arguments.of(false, false));
    }

    /**
     * Marks this model as handled.
     */
    public void markAsHandled() {
        this.handled = true;
    }

    /**
     * Marks this model as skipped. According to the specification a skipped
     * state overrides a previously handled state, therefore the handled flag
     * is cleared.
     */
    public void markAsSkipped() {
        this.skipped = true;
        // a skip overrides a previous handled state
        this.handled = false;
    }

    /**
     * Returns {@code true} if the model has been marked as handled.
     *
     * @return {@code true} when the model is handled, {@code false} otherwise.
     */
    public boolean isHandled() {
        return this.handled;
    }

    /**
     * Returns {@code true} if the model has **not** been handled.
     *
     * @return {@code true} when the model is not handled.
     */
    public boolean isUnhandled() {
        return !this.handled;
    }

    /**
     * Clears all mutable state so that the instance can be reused.
     */
    public void resetForReuse() {
        this.handled = false;
        this.skipped = false;
    }

    /**
     * Creates a duplicate of the supplied {@code source} model. All mutable
     * state (handled / skipped flags) is copied to the new instance.
     *
     * @param source the model to duplicate; must not be {@code null}
     * @return a new {@link Model} instance with the same state as {@code source}
     */
    public static Model duplicate(Model source) {
        if (source == null) {
            throw new IllegalArgumentException("source model must not be null");
        }
        Model copy = new Model();
        copy.handled = source.handled;
        copy.skipped = source.skipped;
        return copy;
    }

    /**
     * By default a newly constructed {@link Model} should not be marked as handled.
     */
    @Test
    void shouldReturnFalseWhenModelIsNew() {
        assertFalse(model.isHandled(), "A newly created Model must report handled == false");
    }

    /**
     * After invoking {@link Model#markAsHandled()}, {@link Model#isHandled()}
     * must return {@code true}.
     */
    @Test
    void shouldReturnTrueAfterMarkAsHandled() {
        model.markAsHandled();
        assertTrue(model.isHandled(), "Model should report handled == true after markAsHandled()");
    }

    /**
     * Marking a model as skipped must not affect the handled flag.
     */
    @Test
    void shouldRemainFalseWhenMarkedAsSkipped() {
        model.markAsSkipped();
        assertFalse(model.isHandled(), "Model should report handled == false after markAsSkipped()");
    }

    /**
     * A model that has been marked as handled and then marked as skipped should
     * still report {@code true} for {@link Model#isHandled()} because the
     * handled flag is independent of the skipped flag.
     */
    @Test
    void shouldStayTrueWhenHandledThenSkipped() {
        // given
        model.markAsHandled();
        model.markAsSkipped();
        // when
        boolean handled = model.isHandled();
        // then
        assertTrue(handled, "Handled flag must stay true even after markAsSkipped()");
    }

    /**
     * According to the JSON test suite, a model that is first marked as handled
     * and later marked as skipped should report {@code false} for
     * {@link Model#isHandled()}. This reflects the rule that a skipped state
     * overrides a previous handled state.
     */
    @Test
    void shouldReturnFalseWhenHandledThenSkipped() {
        model.markAsHandled();
        model.markAsSkipped();
        assertFalse(model.isHandled(), "Handled flag must be cleared after markAsSkipped() according to spec");
    }

    /**
     * {@link Model#duplicate(Model)} must preserve the handled flag of the source
     * model. This parameterized test covers both the {@code true} and {@code false}
     * scenarios.
     *
     * @param sourceHandled the handled state of the source model
     * @param expected      the expected handled state of the duplicate
     */
    @ParameterizedTest(name = "duplicate retains handled={0} → expected={1}")
    @MethodSource("duplicateProvider")
    void duplicateShouldRetainHandledState(boolean sourceHandled, boolean expected) {
        if (sourceHandled) {
            model.markAsHandled();
        }
        Model duplicate = Model.duplicate(model);
        assertNotNull(duplicate, "duplicate() must not return null");
        assertEquals(expected, duplicate.isHandled(), () -> "Duplicate should report handled==" + expected + " when source handled==" + sourceHandled);
    }

    /**
     * After a model has been marked as handled, calling {@code resetForReuse()}
     * must clear the handled flag so that {@link Model#isHandled()} returns {@code false}.
     */
    @Test
    void resetForReuseShouldClearHandledFlag() {
        model.markAsHandled();
        assertTrue(model.isHandled(), "Pre‑condition: model must be handled before reset");
        model.resetForReuse();
        assertFalse(model.isHandled(), "After resetForReuse() the model must report handled == false");
    }
}