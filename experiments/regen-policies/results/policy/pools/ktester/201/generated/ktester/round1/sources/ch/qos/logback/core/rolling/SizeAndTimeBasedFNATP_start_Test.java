package ch.qos.logback.core.rolling;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SizeAndTimeBasedFNATP_start_Test {

    /**
     * Instance of the class under test
     */
    private SizeAndTimeBasedFNATP<Object> fnatp;

    /**
     * Mocked Logback context used to capture status messages
     */
    @Mock
    private Context mockContext;

    /**
     * Mocked status manager that receives warnings from the class
     */
    @Mock
    private StatusManager mockStatusManager;

    /**
     * Mocked rolling policy required by {@code SizeAndTimeBasedFNATP}
     */
    @Mock
    private TimeBasedRollingPolicy<Object> mockTbrp;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the object under test.
        fnatp = new SizeAndTimeBasedFNATP<>();
        // Wire the mocked Context and its StatusManager.
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        fnatp.setContext(mockContext);
        // The triggering policy needs a reference to a TimeBasedRollingPolicy.
        // The real implementation uses the setter {@code setTimeBasedRollingPolicy}.
        // If the method is not public we fall back to reflection (unlikely).
        try {
            fnatp.setTimeBasedRollingPolicy(mockTbrp);
        } catch (NoSuchMethodError e) {
            // NoSuchMethodException is never thrown here
            // Defensive fallback – use reflection to set the private field.
            try {
                java.lang.reflect.Field f = fnatp.getClass().getDeclaredField("tbrp");
                f.setAccessible(true);
                f.set(fnatp, mockTbrp);
            } catch (Exception ex) {
                throw new IllegalStateException("Unable to inject mock TimeBasedRollingPolicy", ex);
            }
        }
        // By default provide a valid pattern so that the happy‑path tests succeed.
        when(mockTbrp.getFileNamePattern()).thenReturn("log-%d{yyyy-MM-dd}.%i.gz");
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        clearInvocations(mockContext, mockStatusManager, mockTbrp);
    }

    /**
     * Verifies that invoking {@code start()} on {@link SizeAndTimeBasedFNATP}
     * adds the expected warning message and delegates to the superclass
     * implementation (which is exercised implicitly – if it threw, the test
     * would fail).
     */
    @Test
    void startAddsRenameWarning() {
        // When
        fnatp.start();
        // Then – capture the status added to the manager.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status capturedStatus = statusCaptor.getValue();
        assertNotNull(capturedStatus, "A status should have been added");
        assertTrue(capturedStatus.getMessage().contains("SizeAndTimeBasedFNATP class was renamed as SizeAndTimeBasedFileNamingAndTriggeringPolicy."), "The warning message should mention the class rename");
    }

    /**
     * Calls {@code start()} multiple times and checks that each call produces
     * its own warning. This demonstrates that the method is idempotent with
     * respect to logging.
     */
    @ParameterizedTest
    @ValueSource(ints = { 2, 3, 5 })
    void startMultipleInvocationsProduceWarningEachTime(int repetitions) {
        for (int i = 0; i < repetitions; i++) {
            fnatp.start();
        }
        // Verify that the warning was added exactly {@code repetitions} times.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(repetitions)).add(statusCaptor.capture());
        // Every captured status must contain the rename warning.
        for (Status s : statusCaptor.getAllValues()) {
            assertTrue(s.getMessage().contains("SizeAndTimeBasedFNATP class was renamed as SizeAndTimeBasedFileNamingAndTriggeringPolicy."), "Each warning should contain the rename message");
        }
    }

    /**
     * When the internal {@link Context} is {@code null}, {@code addWarn}
     * (implemented in {@code ContextAwareBase}) throws a {@link NullPointerException}
     * before delegating to the superclass. The test confirms that the exception
     * propagates and that the superclass {@code start()} is never invoked.
     */
    @Test
    void startThrowsWhenContextMissing() {
        // Create a fresh instance that never receives a Context.
        SizeAndTimeBasedFNATP<Object> fnatpNoContext = new SizeAndTimeBasedFNATP<>();
        // Inject the mock rolling policy (required for start()).
        try {
            fnatpNoContext.setTimeBasedRollingPolicy(mockTbrp);
        } catch (NoSuchMethodError e) {
            try {
                java.lang.reflect.Field f = fnatpNoContext.getClass().getDeclaredField("tbrp");
                f.setAccessible(true);
                f.set(fnatpNoContext, mockTbrp);
            } catch (Exception ex) {
                throw new IllegalStateException("Unable to inject mock TimeBasedRollingPolicy", ex);
            }
        }
        // No context is set → addWarn will NPE.
        assertThrows(NullPointerException.class, fnatpNoContext::start);
        verifyNoInteractions(mockStatusManager);
    }

    /**
     * The superclass {@code start()} validates required configuration (e.g.
     * {@code fileNamePattern}). If the pattern is not set, it throws an
     * {@link IllegalStateException}. This test confirms that the subclass does
     * not swallow that exception.
     *
     * <p>Note: The exact property name is inferred from Logback's typical API.
     * If the real superclass uses a different validation mechanism, the test
     * may need to be adjusted accordingly.
     */
    @Test
    void startPropagatesSuperclassIllegalStateException() {
        // Simulate missing pattern.
        when(mockTbrp.getFileNamePattern()).thenReturn(null);
        IllegalStateException ise = assertThrows(IllegalStateException.class, () -> fnatp.start());
        // The warning should still be added before the exception propagates.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertNotNull(captured);
        assertTrue(captured.getMessage().contains("SizeAndTimeBasedFNATP class was renamed as SizeAndTimeBasedFileNamingAndTriggeringPolicy."), "Warning should contain the rename message");
    }

    /**
     * Forces the superclass {@code start()} to throw an {@link AssertionError}
     * (a serious {@link Error}) by deliberately mis‑configuring the policy.
     * The test ensures that such errors are not caught by the subclass.
     */
    @Test
    void startPropagatesSuperclassError() {
        // An empty pattern triggers an AssertionError in the superclass.
        when(mockTbrp.getFileNamePattern()).thenReturn("");
        Error error = assertThrows(Error.class, () -> fnatp.start());
        // Verify that the warning was still logged before the error.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertNotNull(captured);
        assertTrue(captured.getMessage().contains("SizeAndTimeBasedFNATP class was renamed as SizeAndTimeBasedFileNamingAndTriggeringPolicy."), "Warning should contain the rename message");
    }
}
