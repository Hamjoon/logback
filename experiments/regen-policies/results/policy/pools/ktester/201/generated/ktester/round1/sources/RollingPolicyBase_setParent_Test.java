package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_setParent_Test {

    private TestRollingPolicy policy;

    @Mock
    private FileAppender<?> mockAppender;

    /**
     * Minimal concrete subclass used only for testing.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        // The RollingPolicy interface (implemented by RollingPolicyBase) requires
        // an implementation of {@code getActiveFileName()}. For the purpose of
        // these tests the method can return {@code null}.
        @Override
        public String getActiveFileName() {
            return null;
        }

        // The {@code rollover()} method is also abstract in {@link RollingPolicy};
        // a no‑op implementation is sufficient for the tests.
        @Override
        public void rollover() throws RolloverFailure {
            // no‑op
        }

        // {@code start()} and {@code stop()} are already concrete in the base
        // class, but the {@code LifeCycle} contract still expects them to be
        // overridden in a concrete subclass. The implementations are no‑ops.
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }
    }

    /**
     * A simple concrete subclass of {@link FileAppender} used in one test case.
     */
    private static class CustomFileAppender extends FileAppender<Object> {

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        policy = new TestRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid cross‑test interference.
        reset(mockAppender);
    }

    private static Stream<Arguments> provideSetParentArguments() {
        FileAppender<?> mock = mock(FileAppender.class);
        return Stream.of(// non‑null case
        Arguments.of(mock, mock), // null case
        Arguments.of(null, null));
    }

    /**
     * Verifies that {@code setParent} accepts a non‑null {@link FileAppender}
     * without throwing and that the parent information can be retrieved via
     * the public {@code getParentsRawFileProperty()} method.
     */
    @Test
    void setParent_assignsAppender_andExposesParentFileProperty() {
        // Arrange
        when(mockAppender.getFile()).thenReturn("application.log");
        // Act
        policy.setParent(mockAppender);
        // Assert
        assertEquals("application.log", policy.getParentsRawFileProperty(), "The file name reported by the policy should match the parent's file name.");
        // Additionally verify the internal reference via reflection.
        assertSame(mockAppender, getParentViaReflection(policy), "The internal parent field should reference the supplied appender.");
    }

    /**
     * Verifies that calling {@code setParent} with {@code null} does not cause
     * a {@link NullPointerException} and that the policy reports {@code null}
     * for the parent's raw file property.
     */
    @Test
    void setParent_acceptsNullParent() {
        // Act
        policy.setParent(null);
        // Assert
        assertNull(policy.getParentsRawFileProperty(), "When the parent is null, the raw file property should also be null.");
        // Verify the internal field is cleared.
        assertNull(getParentViaReflection(policy), "The internal parent field should be null after setting a null parent.");
    }

    /**
     * Helper that uses reflection to read the private {@code parent} field of
     * {@link RollingPolicyBase}. This allows us to verify the exact object that
     * {@code setParent} stored without relying on public getters.
     */
    @SuppressWarnings("unchecked")
    private static FileAppender<?> getParentViaReflection(RollingPolicyBase policy) {
        try {
            Field parentField = RollingPolicyBase.class.getDeclaredField("parent");
            parentField.setAccessible(true);
            return (FileAppender<?>) parentField.get(policy);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to access parent field via reflection", e);
        }
    }

    /**
     * Parameterized test covering the first two cases from the JSON spec:
     *   1) a non‑null mock appender,
     *   2) a null appender.
     *
     * The test asserts that the internal {@code parent} field references exactly
     * the object supplied to {@code setParent}.
     */
    @ParameterizedTest(name = "[{index}] appender={0}")
    @MethodSource("provideSetParentArguments")
    void setParent_storesProvidedAppender(FileAppender<?> appender, FileAppender<?> expectedParent) {
        // Act
        policy.setParent(appender);
        // Assert
        assertSame(expectedParent, getParentViaReflection(policy), "The internal parent field should reference the appender passed to setParent.");
    }

    /**
     * Ensures that a second call to {@code setParent} overwrites the previous
     * reference. This corresponds to the third case in the JSON spec.
     */
    @Test
    void setParent_overwritesPreviousParent() {
        // Arrange two distinct mock appenders
        FileAppender<?> firstAppender = mock(FileAppender.class);
        FileAppender<?> secondAppender = mock(FileAppender.class);
        // Act – first call
        policy.setParent(firstAppender);
        // Act – second call
        policy.setParent(secondAppender);
        // Assert – the internal field should now reference the second appender
        assertSame(secondAppender, getParentViaReflection(policy), "The second call to setParent should overwrite the previous parent reference.");
    }

    /**
     * Verifies that {@code setParent} works with any subclass of {@link FileAppender},
     * not only with the mock generated by Mockito. This implements the
     * {@code setParent_subclass} group from the JSON test cases.
     */
    @Test
    void setParent_acceptsConcreteFileAppenderSubclass() {
        // Arrange
        CustomFileAppender customAppender = new CustomFileAppender();
        // Act
        policy.setParent(customAppender);
        // Assert – internal field should reference the concrete subclass instance
        assertSame(customAppender, getParentViaReflection(policy), "setParent should accept and store a concrete subclass of FileAppender.");
    }
}
