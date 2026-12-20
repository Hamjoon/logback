package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import ch.qos.logback.core.rolling.helper.CompressionMode;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_isParentPrudent_Test {

    /**
     * The mock {@link FileAppender} that will act as the parent of the policy.
     */
    @Mock
    private FileAppender<?> mockParent;

    /**
     * Instance of the concrete test policy.
     */
    private TestRollingPolicy policy;

    /**
     * Concrete implementation of the abstract {@link RollingPolicyBase} used for testing.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        // Minimal implementation of the RollingPolicy interface – all methods are no‑ops
        // or return benign defaults because the tests only exercise {@code isParentPrudent()}.
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public CompressionMode getCompressionMode() {
            return compressionMode;
        }

        @Override
        public String getFileNamePattern() {
            return fileNamePatternStr;
        }

        @Override
        public String getParentsRawFileProperty() {
            return null;
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        @Override
        public String getActiveFileName() {
            return null;
        }

        // The abstract method required by RollingPolicyBase that is irrelevant for this test.
        @Override
        public void rollover() throws RolloverFailure {
            // no‑op for testing purposes
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh policy instance for each test and inject the mocked parent.
        policy = new TestRollingPolicy();
        policy.setParent(mockParent);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction bleed‑through between tests.
        reset(mockParent);
    }

    /**
     * Provides the different exception classes that the mocked parent should throw.
     */
    private static Stream<Class<? extends Throwable>> exceptionProvider() {
        return Stream.of(IllegalStateException.class, IllegalArgumentException.class, RuntimeException.class);
    }

    @Test
    @DisplayName("isParentPrudent() returns true when parent reports prudent")
    void returnsTrueWhenParentIsPrudent() {
        // given
        when(mockParent.isPrudent()).thenReturn(true);
        // when
        boolean result = policy.isParentPrudent();
        // then
        assertTrue(result, "Expected isParentPrudent() to return true when parent.isPrudent() is true");
        verify(mockParent, times(1)).isPrudent();
    }

    @Test
    @DisplayName("isParentPrudent() returns false when parent reports non‑prudent")
    void returnsFalseWhenParentIsNotPrudent() {
        // given
        when(mockParent.isPrudent()).thenReturn(false);
        // when
        boolean result = policy.isParentPrudent();
        // then
        assertFalse(result, "Expected isParentPrudent() to return false when parent.isPrudent() is false");
        verify(mockParent, times(1)).isPrudent();
    }

    @Test
    @DisplayName("isParentPrudent() throws NPE when parent is not set")
    void throwsNpeWhenParentIsNull() {
        // given
        policy.setParent(null);
        // when / then
        assertThrows(NullPointerException.class, policy::isParentPrudent, "Expected isParentPrudent() to throw NullPointerException when parent is null");
    }

    @ParameterizedTest(name = "isParentPrudent() propagates {0}")
    @MethodSource("exceptionProvider")
    @DisplayName("isParentPrudent() propagates exception thrown by parent")
    void propagatesExceptionFromParent(Class<? extends Throwable> exceptionClass) {
        // given – make the mock throw the supplied exception when isPrudent() is called
        when(mockParent.isPrudent()).thenThrow(exceptionClass);
        // when / then – the same exception type must be observed by the caller
        assertThrows(exceptionClass, policy::isParentPrudent, "Expected isParentPrudent() to propagate " + exceptionClass.getSimpleName());
        verify(mockParent, times(1)).isPrudent();
    }
}
