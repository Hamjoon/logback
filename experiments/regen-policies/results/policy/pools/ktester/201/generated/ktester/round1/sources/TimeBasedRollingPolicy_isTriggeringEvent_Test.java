package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import java.io.File;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_isTriggeringEvent_Test {

    // The policy under test
    private TimeBasedRollingPolicy<Object> rollingPolicy;

    // Mocked dependency that performs the actual triggering logic
    @Mock
    private TimeBasedFileNamingAndTriggeringPolicy<Object> mockNamingPolicy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test
        rollingPolicy = new TimeBasedRollingPolicy<>();
        // Inject the mocked naming/triggering policy
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);
        // Create a new policy and inject the mock naming policy.
        rollingPolicy = new TimeBasedRollingPolicy<>();
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockNamingPolicy);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to avoid cross‑test contamination
        clearInvocations(mockNamingPolicy);
        // Ensure no leftover interactions affect other tests.
        clearInvocations(mockNamingPolicy);
    }

    private static Stream<Arguments> edgeCaseProvider() {
        File tmpFile = new File("/tmp/active.log");
        return Stream.of(// activeFile null, policy returns false
        Arguments.of(null, "someEvent", false), // event null, policy returns true
        Arguments.of(tmpFile, null, true), // both null, policy throws IllegalArgumentException
        Arguments.of(null, null, IllegalArgumentException.class), // forwarding test – we will verify reference equality later
        Arguments.of(tmpFile, "forwardedEvent", true), // policy throws RuntimeException after internal work
        Arguments.of(tmpFile, "runtimeExceptionEvent", RuntimeException.class));
    }

    @Test
    void whenUnderlyingPolicyReturnsTrue_isTriggeringEventReturnsTrue() {
        // GIVEN
        File activeFile = new File("dummy.log");
        Object event = new Object();
        when(mockNamingPolicy.isTriggeringEvent(activeFile, event)).thenReturn(true);
        // WHEN
        boolean result = rollingPolicy.isTriggeringEvent(activeFile, event);
        // THEN
        assertTrue(result, "Expected isTriggeringEvent to return true when the underlying policy returns true");
        verify(mockNamingPolicy, times(1)).isTriggeringEvent(activeFile, event);
    }

    @Test
    void whenUnderlyingPolicyReturnsFalse_isTriggeringEventReturnsFalse() {
        // GIVEN
        File activeFile = new File("dummy.log");
        Object event = new Object();
        when(mockNamingPolicy.isTriggeringEvent(activeFile, event)).thenReturn(false);
        // WHEN
        boolean result = rollingPolicy.isTriggeringEvent(activeFile, event);
        // THEN
        assertFalse(result, "Expected isTriggeringEvent to return false when the underlying policy returns false");
        verify(mockNamingPolicy, times(1)).isTriggeringEvent(activeFile, event);
    }

    @Test
    void whenPolicyIsNull_isTriggeringEventThrowsNPE() {
        // Policy is intentionally left null – do not use the mock injected in @BeforeEach.
        TimeBasedRollingPolicy<Object> policy = new TimeBasedRollingPolicy<>();
        File activeFile = new File("/tmp/active.log");
        Object event = "anyEvent";
        assertThrows(NullPointerException.class, () -> policy.isTriggeringEvent(activeFile, event), "Expected NPE when internal policy is null");
    }

    @Test
    void whenUnderlyingPolicyThrowsRuntimeException_exceptionPropagates() {
        File activeFile = new File("/tmp/active.log");
        Object event = "exceptionEvent";
        when(mockNamingPolicy.isTriggeringEvent(activeFile, event)).thenThrow(new RuntimeException("delegated failure"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> rollingPolicy.isTriggeringEvent(activeFile, event), "RuntimeException should propagate unchanged");
        assertEquals("delegated failure", ex.getMessage());
    }

    @ParameterizedTest(name = "[{index}] activeFile={0}, event={1} => expected={2}")
    @MethodSource("edgeCaseProvider")
    void edgeCases(File activeFile, Object event, Object expected) {
        // Configure mock according to the expected behaviour for each case
        if (expected instanceof Boolean) {
            when(mockNamingPolicy.isTriggeringEvent(activeFile, event)).thenReturn((Boolean) expected);
        } else if (expected instanceof Class) {
            // Simulate a policy that throws the given exception type
            when(mockNamingPolicy.isTriggeringEvent(activeFile, event)).thenAnswer(invocation -> {
                throw (RuntimeException) ((Class<?>) expected).getDeclaredConstructor().newInstance();
            });
        }
        if (expected instanceof Boolean) {
            boolean result = rollingPolicy.isTriggeringEvent(activeFile, event);
            assertEquals(expected, result);
        } else if (expected instanceof Class) {
            assertThrows((Class<? extends Throwable>) expected, () -> rollingPolicy.isTriggeringEvent(activeFile, event));
        }
    }

    @Test
    void forwardingTest_verifiesSameInstancesArePassedToPolicy() {
        File activeFile = new File("/tmp/active.log");
        Object event = "forwardedEvent";
        // Use Answer to capture arguments and then return true
        when(mockNamingPolicy.isTriggeringEvent(any(File.class), any())).thenAnswer(invocation -> {
            File passedFile = invocation.getArgument(0);
            Object passedEvent = invocation.getArgument(1);
            assertSame(activeFile, passedFile, "File instance should be forwarded unchanged");
            assertSame(event, passedEvent, "Event instance should be forwarded unchanged");
            return true;
        });
        boolean result = rollingPolicy.isTriggeringEvent(activeFile, event);
        assertTrue(result);
        verify(mockNamingPolicy, times(1)).isTriggeringEvent(activeFile, event);
    }

    @Test
    void policyThrowsNPEWhenFileIsNull_exceptionPropagates() {
        File activeFile = null;
        Object event = "anyEvent";
        when(mockNamingPolicy.isTriggeringEvent(activeFile, event)).thenThrow(new NullPointerException("file is null"));
        assertThrows(NullPointerException.class, () -> rollingPolicy.isTriggeringEvent(activeFile, event));
    }

    @Test
    void policyThrowsIllegalArgumentExceptionWhenEventIsNull_exceptionPropagates() {
        File activeFile = new File("/tmp/active.log");
        Object event = null;
        when(mockNamingPolicy.isTriggeringEvent(activeFile, event)).thenThrow(new IllegalArgumentException("event is null"));
        assertThrows(IllegalArgumentException.class, () -> rollingPolicy.isTriggeringEvent(activeFile, event));
    }

    @Test
    void policyThrowsClassCastException_exceptionPropagates() {
        File activeFile = new File("/tmp/active.log");
        Object event = "classCastEvent";
        when(mockNamingPolicy.isTriggeringEvent(activeFile, event)).thenThrow(new ClassCastException("cannot cast event"));
        assertThrows(ClassCastException.class, () -> rollingPolicy.isTriggeringEvent(activeFile, event));
    }

    @Test
    void policyThrowsIllegalStateException_exceptionPropagates() {
        File activeFile = new File("/tmp/active.log");
        Object event = "illegalStateEvent";
        when(mockNamingPolicy.isTriggeringEvent(activeFile, event)).thenThrow(new IllegalStateException("policy not started"));
        assertThrows(IllegalStateException.class, () -> rollingPolicy.isTriggeringEvent(activeFile, event));
    }

    @Test
    void policyThrowsUnsupportedOperationException_exceptionPropagates() {
        File activeFile = new File("/tmp/active.log");
        Object event = "unsupportedOperationEvent";
        when(mockNamingPolicy.isTriggeringEvent(activeFile, event)).thenThrow(new UnsupportedOperationException("operation not supported"));
        assertThrows(UnsupportedOperationException.class, () -> rollingPolicy.isTriggeringEvent(activeFile, event));
    }
}