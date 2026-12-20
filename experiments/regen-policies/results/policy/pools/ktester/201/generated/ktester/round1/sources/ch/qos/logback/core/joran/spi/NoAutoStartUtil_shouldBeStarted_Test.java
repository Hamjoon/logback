package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.spi.LifeCycle;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class NoAutoStartUtil_shouldBeStarted_Test {

    @NoAutoStart
    private static class AnnotatedComponent implements LifeCycle {

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return false;
        }
    }

    @NoAutoStart
    private static class BaseAnnotated implements LifeCycle {

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return false;
        }
    }

    private static class SubClassInheritingAnnotation extends BaseAnnotated {
        // No additional code – inherits @NoAutoStart from BaseAnnotated
    }

    @NoAutoStart
    private interface NoAutoStartInterface {
    }

    private static class InterfaceImpl implements NoAutoStartInterface, LifeCycle {

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return false;
        }
    }

    /**
     * LifeCycle implementation **without** the {@code @NoAutoStart} annotation.
     */
    private static class LifeCycleImplWithoutNoAutoStart implements LifeCycle {

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return false;
        }
    }

    /**
     * LifeCycle implementation **with** the {@code @NoAutoStart} annotation.
     */
    @NoAutoStart
    private static class LifeCycleImplWithNoAutoStart implements LifeCycle {

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return false;
        }
    }

    /**
     * Supplies the test data for {@link #shouldBeStartedParameterized(Object, boolean)}.
     */
    private static Stream<Arguments> provideShouldBeStartedCases() {
        return Stream.of(// Object implements LifeCycle and is NOT annotated with @NoAutoStart → true
        Arguments.of(new LifeCycleImplWithoutNoAutoStart(), true), // Object implements LifeCycle and IS annotated with @NoAutoStart → false
        Arguments.of(new LifeCycleImplWithNoAutoStart(), false), // Plain String does not implement LifeCycle → false
        Arguments.of("plain string", false), // Null reference → false
        Arguments.of(null, false));
    }

    /**
     * When the object implements {@link LifeCycle} and is **not** marked with
     * {@code @NoAutoStart}, {@link NoAutoStartUtil#shouldBeStarted(Object)} must
     * return {@code true}.
     */
    @Test
    void shouldReturnTrueWhenLifeCycleNotAnnotated() {
        // Using a plain anonymous implementation of LifeCycle – it has no @NoAutoStart annotation.
        LifeCycle lc = new LifeCycle() {

            @Override
            public void start() {
            }

            @Override
            public void stop() {
            }

            @Override
            public boolean isStarted() {
                return false;
            }
        };
        assertTrue(NoAutoStartUtil.shouldBeStarted(lc), "LifeCycle instance without @NoAutoStart should be started");
    }

    /**
     * When the object implements {@link LifeCycle} **and** is annotated with
     * {@code @NoAutoStart}, the method must return {@code false}.
     */
    @Test
    void shouldReturnFalseWhenLifeCycleAnnotated() {
        AnnotatedComponent component = new AnnotatedComponent();
        assertFalse(NoAutoStartUtil.shouldBeStarted(component), "LifeCycle instance annotated with @NoAutoStart must not be started");
    }

    /**
     * Objects that do not implement {@link LifeCycle} must always yield {@code false},
     * regardless of any annotation.
     */
    @Test
    void shouldReturnFalseWhenNotLifeCycle() {
        Object plainObject = new Object();
        assertFalse(NoAutoStartUtil.shouldBeStarted(plainObject), "Non‑LifeCycle objects must not be started");
    }

    /**
     * Verify that annotation inherited from a superclass is respected.
     */
    @Test
    void shouldReturnFalseWhenAnnotationOnAncestor() {
        SubClassInheritingAnnotation obj = new SubClassInheritingAnnotation();
        assertFalse(NoAutoStartUtil.shouldBeStarted(obj), "LifeCycle subclass inheriting @NoAutoStart must not be started");
    }

    /**
     * Verify that annotation declared on an implemented interface is respected.
     */
    @Test
    void shouldReturnFalseWhenAnnotationOnInterface() {
        InterfaceImpl obj = new InterfaceImpl();
        assertFalse(NoAutoStartUtil.shouldBeStarted(obj), "LifeCycle implementation of @NoAutoStart interface must not be started");
    }

    /**
     * Parameterized test that exercises the four scenarios described in the
     * supplied JSON: a plain LifeCycle, a LifeCycle annotated with {@code @NoAutoStart},
     * a non‑LifeCycle object, and a {@code null} reference.
     */
    @ParameterizedTest(name = "{index} => o={0}, expected={1}")
    @MethodSource("provideShouldBeStartedCases")
    void shouldBeStartedParameterized(Object o, boolean expected) {
        assertEquals(expected, NoAutoStartUtil.shouldBeStarted(o), "Unexpected result for input: " + o);
    }
}