package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NoAutoStartUtil_shouldBeStarted_Test {

    /**
     * Same as SimpleLifeCycle but annotated with @NoAutoStart.
     */
    @NoAutoStart
    private static class AnnotatedLifeCycle extends SimpleLifeCycle {
        // No extra behaviour – the presence of the annotation is what matters
    }

    /**
     * Simple implementation of {@link LifeCycle} without any {@code @NoAutoStart}
     * annotation.
     */
    private static class SimpleLifeCycle implements LifeCycle {

        private boolean started = false;

        @Override
        public void start() {
            started = true;
        }

        @Override
        public void stop() {
            started = false;
        }

        @Override
        public boolean isStarted() {
            return started;
        }
    }

    /**
     * Base class annotated with {@code @NoAutoStart}.  It implements {@link LifeCycle}
     * via inheritance from {@link SimpleLifeCycle}.
     *
     * <p>The annotation is deliberately NOT marked {@code @Inherited} in the
     * Logback source, therefore subclasses do NOT inherit it.
     */
    @NoAutoStart
    private static class AnnotatedBase extends SimpleLifeCycle {
        // No extra behaviour
    }

    /**
     * Subclass of {@link AnnotatedBase} that does NOT carry the {@code @NoAutoStart}
     * annotation itself.  According to the semantics of the annotation, this class
     * should be considered *not* annotated.
     */
    private static class SubLifeCycle extends AnnotatedBase {
        // No extra behaviour
    }

    /**
     * Provides the test data for {@link #shouldBeStarted(Object, boolean, String)}.
     *
     * @return a stream of arguments: the object under test, the expected boolean
     *         result, and a description used as the test name.
     */
    private static Stream<Arguments> provideShouldBeStartedCases() {
        return Stream.of(
                Arguments.of(null, false,
                        "When the argument is null, instanceof returns false, so the method should return false."),
                Arguments.of(new Object(), false,
                        "Object does not implement LifeCycle, therefore the method must return false."),
                Arguments.of(new SimpleLifeCycle(), true,
                        "SimpleLifeCycle implements LifeCycle and is not annotated with @NoAutoStart, so the method should return true."),
                Arguments.of(new AnnotatedLifeCycle(), false,
                        "AnnotatedLifeCycle implements LifeCycle and is annotated with @NoAutoStart, therefore the method should return false."),
                Arguments.of(new SubLifeCycle(), true,
                        "SubLifeCycle extends AnnotatedBase (which is @NoAutoStart) but does not inherit the annotation (annotation is not @Inherited). The subclass is a LifeCycle implementation without the annotation, so the method should return true.")
        );
    }

    @Test
    void shouldReturnTrueWhenObjectIsLifeCycleAndNotAnnotated() {
        // given
        SimpleLifeCycle lc = new SimpleLifeCycle();
        // when / then
        assertTrue(NoAutoStartUtil.shouldBeStarted(lc),
                "LifeCycle objects not marked with @NoAutoStart should be started");
    }

    @Test
    void shouldReturnFalseWhenObjectIsLifeCycleButAnnotated() {
        // given
        AnnotatedLifeCycle lc = new AnnotatedLifeCycle();
        // when / then
        assertFalse(NoAutoStartUtil.shouldBeStarted(lc),
                "LifeCycle objects marked with @NoAutoStart must not be started");
    }

    @Test
    void shouldReturnFalseWhenObjectIsNotLifeCycle() {
        // given
        Object plainObject = new Object();
        // when / then
        assertFalse(NoAutoStartUtil.shouldBeStarted(plainObject),
                "Objects that do not implement LifeCycle must not be started");
    }

    /**
     * Verifies that {@link NoAutoStartUtil#shouldBeStarted(Object)} returns the
     * expected boolean for a variety of input objects.
     *
     * @param o          the object passed to {@code shouldBeStarted}
     * @param expected   the expected boolean result
     * @param description a human‑readable description of the scenario (used as the test name)
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("provideShouldBeStartedCases")
    void shouldBeStarted(Object o, boolean expected, String description) {
        assertEquals(expected, NoAutoStartUtil.shouldBeStarted(o), description);
    }
}