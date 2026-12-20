package ch.qos.logback.core.rolling;

import ch.qos.logback.core.FileAppender;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RollingPolicyBase_isParentPrudent_Test {

    private TestRollingPolicy rollingPolicy;

    @Mock
    private FileAppender<?> mockParent;

    /**
     * Concrete subclass of the abstract {@link RollingPolicyBase} used for testing.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        // Minimal implementation – the abstract methods of RollingPolicy are no‑ops for this test.
        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        /**
         * {@inheritDoc}
         * For the purpose of this test the active file name is irrelevant, so we simply return {@code null}.
         */
        @Override
        public String getActiveFileName() {
            return null;
        }

        /**
         * {@inheritDoc}
         * For the purpose of this test the rollover operation is a no‑op.
         */
        @Override
        public void rollover() throws RolloverFailure {
            // no‑op
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test and inject the mocked parent.
        rollingPolicy = new TestRollingPolicy();
        rollingPolicy.setParent(mockParent);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interaction leakage between tests.
        reset(mockParent);
    }

    @Test
    void whenParentIsPrudent_thenIsParentPrudentReturnsTrue() {
        // given
        when(mockParent.isPrudent()).thenReturn(true);
        // when
        boolean result = rollingPolicy.isParentPrudent();
        // then
        assertTrue(result, "isParentPrudent() should return true when parent.isPrudent() is true");
        verify(mockParent, times(1)).isPrudent();
    }

    @Test
    void whenParentIsNotPrudent_thenIsParentPrudentReturnsFalse() {
        // given
        when(mockParent.isPrudent()).thenReturn(false);
        // when
        boolean result = rollingPolicy.isParentPrudent();
        // then
        assertFalse(result, "isParentPrudent() should return false when parent.isPrudent() is false");
        verify(mockParent, times(1)).isPrudent();
    }

    @Test
    void whenParentIsNull_thenIsParentPrudentThrowsNullPointerException() {
        // given: explicitly set the parent to null
        rollingPolicy.setParent(null);
        // when / then
        assertThrows(NullPointerException.class, rollingPolicy::isParentPrudent, "Calling isParentPrudent() with a null parent should throw NullPointerException");
    }

    @Test
    void whenParentThrowsRuntimeException_thenIsParentPrudentPropagatesIt() {
        // given
        RuntimeException ex = new RuntimeException("boom");
        when(mockParent.isPrudent()).thenThrow(ex);
        // when / then
        RuntimeException thrown = assertThrows(RuntimeException.class, rollingPolicy::isParentPrudent, "RuntimeException from parent.isPrudent() must be propagated");
        assertSame(ex, thrown, "Propagated exception should be the original one");
    }

    @Test
    void whenParentThrowsNullPointerException_thenIsParentPrudentPropagatesIt() {
        // given
        NullPointerException ex = new NullPointerException("null parent");
        when(mockParent.isPrudent()).thenThrow(ex);
        // when / then
        NullPointerException thrown = assertThrows(NullPointerException.class, rollingPolicy::isParentPrudent, "NullPointerException from parent.isPrudent() must be propagated");
        assertSame(ex, thrown);
    }

    @Test
    void whenParentThrowsIllegalStateException_thenIsParentPrudentPropagatesIt() {
        // given
        IllegalStateException ex = new IllegalStateException("illegal state");
        when(mockParent.isPrudent()).thenThrow(ex);
        // when / then
        IllegalStateException thrown = assertThrows(IllegalStateException.class, rollingPolicy::isParentPrudent, "IllegalStateException from parent.isPrudent() must be propagated");
        assertSame(ex, thrown);
    }

    @Test
    void whenParentThrowsAssertionError_thenIsParentPrudentPropagatesIt() {
        // given
        AssertionError err = new AssertionError("assertion failed");
        when(mockParent.isPrudent()).thenThrow(err);
        // when / then
        AssertionError thrown = assertThrows(AssertionError.class, rollingPolicy::isParentPrudent, "AssertionError from parent.isPrudent() must be propagated");
        assertSame(err, thrown);
    }

    @Test
    void whenParentIsPrudent_interactionVerifiedExactlyOnce() {
        // given
        when(mockParent.isPrudent()).thenReturn(true);
        // when
        boolean result = rollingPolicy.isParentPrudent();
        // then
        assertTrue(result);
        // Verify that isPrudent() was called exactly once and no other interactions occurred.
        verify(mockParent, times(1)).isPrudent();
        verifyNoMoreInteractions(mockParent);
    }
}
