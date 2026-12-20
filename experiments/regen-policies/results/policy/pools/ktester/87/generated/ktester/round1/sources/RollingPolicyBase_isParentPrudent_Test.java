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

    @Mock
    FileAppender<?> // mocked dependency
    mockParent;

    private TestRollingPolicy policy;

    /**
     * The abstract {@link RollingPolicyBase} requires concrete implementations
     * of the {@link RollingPolicy} lifecycle methods. For the purpose of this
     * unit test we provide no‑op implementations because the method under
     * test does not depend on them.
     */
    private static class TestRollingPolicy extends RollingPolicyBase {

        @Override
        public void start() {
            // no‑op for test
        }

        @Override
        public void stop() {
            // no‑op for test
        }

        @Override
        public boolean isStarted() {
            return false;
        }

        // -----------------------------------------------------------------
        // Required abstract members of RollingPolicy that are not needed for
        // the test – provide minimal stub implementations.
        // -----------------------------------------------------------------
        @Override
        public String getActiveFileName() {
            // Not used in the tests; returning null is acceptable.
            return null;
        }

        @Override
        public void rollover() {
            // No‑op – rolling is irrelevant for the isParentPrudent tests.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh policy instance for each test and inject the mock parent
        policy = new TestRollingPolicy();
        policy.setParent(mockParent);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to avoid cross‑test interference
        reset(mockParent);
    }

    @Test
    void whenParentIsPrudent_isParentPrudentReturnsTrue() {
        // given
        when(mockParent.isPrudent()).thenReturn(true);
        // when
        boolean result = policy.isParentPrudent();
        // then
        assertTrue(result, "Expected isParentPrudent() to return true when parent is prudent");
        verify(mockParent, times(1)).isPrudent();
    }

    @Test
    void whenParentIsNotPrudent_isParentPrudentReturnsFalse() {
        // given
        when(mockParent.isPrudent()).thenReturn(false);
        // when
        boolean result = policy.isParentPrudent();
        // then
        assertFalse(result, "Expected isParentPrudent() to return false when parent is not prudent");
        verify(mockParent, times(1)).isPrudent();
    }

    @Test
    void whenParentNotSet_isParentPrudentThrowsNullPointerException() {
        // given – a policy without a parent
        TestRollingPolicy policyWithoutParent = new TestRollingPolicy();
        // when / then
        assertThrows(NullPointerException.class, policyWithoutParent::isParentPrudent, "Calling isParentPrudent() without a parent should throw NPE");
    }

    @Test
    void whenParentThrowsIllegalStateException_isParentPrudentPropagatesIt() {
        // given
        when(mockParent.isPrudent()).thenThrow(new IllegalStateException("illegal state"));
        // when / then
        assertThrows(IllegalStateException.class, () -> policy.isParentPrudent(), "IllegalStateException should be propagated unchanged");
    }

    @Test
    void whenParentThrowsIllegalArgumentException_isParentPrudentPropagatesIt() {
        // given
        when(mockParent.isPrudent()).thenThrow(new IllegalArgumentException("bad argument"));
        // when / then
        assertThrows(IllegalArgumentException.class, () -> policy.isParentPrudent(), "IllegalArgumentException should be propagated unchanged");
    }

    @Test
    void whenParentThrowsRuntimeException_isParentPrudentPropagatesIt() {
        // given
        when(mockParent.isPrudent()).thenThrow(new RuntimeException("runtime problem"));
        // when / then
        assertThrows(RuntimeException.class, () -> policy.isParentPrudent(), "RuntimeException should be propagated unchanged");
    }

    @Test
    void whenParentThrowsError_isParentPrudentPropagatesIt() {
        // given
        when(mockParent.isPrudent()).thenThrow(new AssertionError("assertion failed"));
        // when / then
        assertThrows(AssertionError.class, () -> policy.isParentPrudent(), "Error (AssertionError) should be propagated unchanged");
    }

    @Test
    void whenParentPrudentFlagChanges_isParentPrudentReflectsLatestValue() {
        // given – first call returns false, second call returns true
        when(mockParent.isPrudent()).thenReturn(false).thenReturn(true);
        // first invocation
        assertFalse(policy.isParentPrudent(), "First call should return false (parent not prudent)");
        // second invocation
        assertTrue(policy.isParentPrudent(), "Second call should return true (parent became prudent)");
        // verify that isPrudent() was called exactly twice
        verify(mockParent, times(2)).isPrudent();
    }

    @Test
    void whenUsingSpyParent_isParentPrudentCallsParentExactlyOnce() {
        // Create a real FileAppender instance – we only need its isPrudent() behaviour.
        @SuppressWarnings("unchecked")
        FileAppender<Object> realAppender = new FileAppender<>();
        // Configure the real appender to be prudent.
        realAppender.setPrudent(true);
        // Spy on the real instance.
        FileAppender<Object> spyAppender = spy(realAppender);
        // inject spy
        policy.setParent(spyAppender);
        // when
        boolean result = policy.isParentPrudent();
        // then
        assertTrue(result, "Expected true when spy parent reports prudent");
        verify(spyAppender, times(1)).isPrudent();
    }
}
