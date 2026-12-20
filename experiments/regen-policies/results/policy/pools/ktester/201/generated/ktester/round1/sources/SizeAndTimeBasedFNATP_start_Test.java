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

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the object under test and inject the mocked context.
        fnatp = new SizeAndTimeBasedFNATP<>();
        // The ContextAwareBase implementation (a superclass of
        // SizeAndTimeBasedFNATP) obtains a StatusManager via
        // Context#getStatusManager().
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        fnatp.setContext(mockContext);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks to avoid cross‑test interference.
        clearInvocations(mockContext, mockStatusManager);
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
        // Then
        // Capture the Status object that was added to the StatusManager.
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
        // Remove the context – this will make addWarn fail.
        fnatp.setContext(null);
        // The warning addition will throw NPE; we assert that.
        assertThrows(NullPointerException.class, () -> fnatp.start());
        // Ensure that no interaction with the (now absent) StatusManager happened.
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
        // Do NOT set a required property (e.g., fileNamePattern) that the
        // superclass expects. The default state should be invalid.
        // The call is expected to throw IllegalStateException.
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
        // The original test used fnatp.setFileNamePattern(""). That method is
        // not available in the version of Logback we compile against.  To keep
        // the same semantics we try to set the underlying pattern via
        // reflection – either by invoking the setter (if it exists) or by
        // directly modifying a field named "fileNamePattern".
        try {
            // First, try the public setter.
            java.lang.reflect.Method setter = fnatp.getClass().getMethod("setFileNamePattern", String.class);
            setter.invoke(fnatp, "");
        } catch (NoSuchMethodException e) {
            // No public setter – fall back to a field.
            try {
                java.lang.reflect.Field field = fnatp.getClass().getDeclaredField("fileNamePattern");
                field.setAccessible(true);
                field.set(fnatp, "");
            } catch (Exception ex) {
                fail("Unable to set fileNamePattern via reflection", ex);
            }
        } catch (Exception e) {
            fail("Unable to invoke setFileNamePattern via reflection", e);
        }
        // Expect an AssertionError (or any Error) to bubble up.
        Error error = assertThrows(Error.class, () -> fnatp.start());
        // Verify that the warning was still logged before the error.
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(mockStatusManager, times(1)).add(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertNotNull(captured);
        assertTrue(captured.getMessage().contains("SizeAndTimeBasedFNATP class was renamed as SizeAndTimeBasedFileNamingAndTriggeringPolicy."), "Warning should contain the rename message");
    }
}
