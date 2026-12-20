package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import static org.mockito.Mockito.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addWarn_Test {

    /**
     * Mocked Logback context
     */
    @Mock
    Context mockContext;

    /**
     * Mocked StatusManager returned by the context
     */
    @Mock
    StatusManager mockStatusManager;

    /**
     * The instance under test
     */
    ContextAwareImpl contextAware;

    /**
     * An arbitrary origin object used when constructing the instance
     */
    private static final Object ORIGIN = "test-origin";

    /**
     * A default origin object used for most tests
     */
    private static final Object DEFAULT_ORIGIN = "test-origin";

    @BeforeEach
    void setupBeforeEach() {
        // Context returns the mocked StatusManager.
        // The stub may be unused in some tests (e.g., addWarn_nullContext), so we make it lenient.
        lenient().when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Create the ContextAwareImpl with the mocked context and a known origin.
        // The constructor signature is assumed to be (Context, Object) as used in the
        // original test framework.
        contextAware = new ContextAwareImpl(mockContext, DEFAULT_ORIGIN);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions to keep each test isolated.
        clearInvocations(mockContext, mockStatusManager);
    }

    @Test
    void addWarn_shouldCreateWarnStatusWithMessageAndOrigin_andPassItToStatusManager() {
        // GIVEN
        String warningMessage = "Something went wrong";
        // WHEN
        contextAware.addWarn(warningMessage);
        // THEN
        // Capture the status that was passed to the StatusManager.
        ArgumentCaptor<WarnStatus> captor = ArgumentCaptor.forClass(WarnStatus.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        WarnStatus capturedStatus = captor.getValue();
        assertNotNull(capturedStatus, "Captured WarnStatus should not be null");
        assertEquals(warningMessage, capturedStatus.getMessage(), "WarnStatus should contain the message supplied to addWarn");
        assertEquals(ORIGIN, capturedStatus.getOrigin(), "WarnStatus should contain the origin object supplied to the ContextAwareImpl");
    }

    /**
     * Basic scenario – non‑empty message, default origin.
     */
    @Test
    void addWarn_basic() {
        // GIVEN
        String warningMessage = "Standard warning message";
        // WHEN
        contextAware.addWarn(warningMessage);
        // THEN
        ArgumentCaptor<WarnStatus> captor = ArgumentCaptor.forClass(WarnStatus.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        WarnStatus captured = captor.getValue();
        assertNotNull(captured, "Captured WarnStatus should not be null");
        assertEquals(warningMessage, captured.getMessage(), "WarnStatus should contain the supplied message");
        assertEquals(DEFAULT_ORIGIN, captured.getOrigin(), "WarnStatus should contain the default origin");
    }

    /**
     * Empty string as the warning message – should be propagated unchanged.
     */
    @Test
    void addWarn_emptyMessage() {
        // GIVEN
        String emptyMessage = "";
        // WHEN
        contextAware.addWarn(emptyMessage);
        // THEN
        ArgumentCaptor<WarnStatus> captor = ArgumentCaptor.forClass(WarnStatus.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        WarnStatus captured = captor.getValue();
        assertEquals(emptyMessage, captured.getMessage(), "WarnStatus should contain the empty message");
        assertEquals(DEFAULT_ORIGIN, captured.getOrigin(), "Origin should remain the default one");
    }

    /**
     * {@code null} message – the method must not throw and must store {@code null}
     * inside the created {@link WarnStatus}.
     */
    @Test
    void addWarn_nullMessage() {
        // GIVEN
        String nullMessage = null;
        // WHEN / THEN – no exception should be thrown
        assertDoesNotThrow(() -> contextAware.addWarn(nullMessage));
        // Verify that a WarnStatus with a {@code null} message was added.
        ArgumentCaptor<WarnStatus> captor = ArgumentCaptor.forClass(WarnStatus.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        WarnStatus captured = captor.getValue();
        assertNull(captured.getMessage(), "WarnStatus message should be null");
        assertEquals(DEFAULT_ORIGIN, captured.getOrigin(), "Origin should remain the default one");
    }

    /**
     * Custom origin – replace the default origin via reflection and verify that
     * the created {@link WarnStatus} carries the new origin.
     */
    @Test
    void addWarn_customOrigin() throws Exception {
        // GIVEN
        String customOrigin = "MyCustomOrigin";
        // Replace the final 'origin' field using reflection.
        Field originField = ContextAwareImpl.class.getDeclaredField("origin");
        originField.setAccessible(true);
        originField.set(contextAware, customOrigin);
        String warningMessage = "Origin test";
        // WHEN
        contextAware.addWarn(warningMessage);
        // THEN
        ArgumentCaptor<WarnStatus> captor = ArgumentCaptor.forClass(WarnStatus.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        WarnStatus captured = captor.getValue();
        assertEquals(warningMessage, captured.getMessage(), "WarnStatus should contain the supplied message");
        assertEquals(customOrigin, captured.getOrigin(), "WarnStatus should contain the custom origin");
    }

    /**
     * Null {@link Context} – the method must not throw and must simply return
     * without trying to forward the status to a {@link StatusManager}.
     */
    @Test
    void addWarn_nullContext() {
        // GIVEN
        ContextAwareImpl instanceWithNullContext = new ContextAwareImpl(null, DEFAULT_ORIGIN);
        String warningMessage = "No context";
        // WHEN / THEN – ensure no exception is thrown.
        assertDoesNotThrow(() -> instanceWithNullContext.addWarn(warningMessage));
        // Since the context is null, there is no StatusManager to interact with.
        // Verify that the mocked StatusManager (which belongs to the other instance)
        // was never called.
        verifyNoInteractions(mockStatusManager);
    }

    /**
     * Null origin – after setting the origin field to {@code null} via reflection,
     * the created {@link WarnStatus} must contain a {@code null} origin but still
     * be added to the StatusManager.
     */
    @Test
    void addWarn_nullOrigin() throws Exception {
        // GIVEN
        // Set the origin field to null using reflection.
        Field originField = ContextAwareImpl.class.getDeclaredField("origin");
        originField.setAccessible(true);
        originField.set(contextAware, null);
        String warningMessage = "Null origin test";
        // WHEN
        contextAware.addWarn(warningMessage);
        // THEN
        ArgumentCaptor<WarnStatus> captor = ArgumentCaptor.forClass(WarnStatus.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        WarnStatus captured = captor.getValue();
        assertEquals(warningMessage, captured.getMessage(), "WarnStatus should contain the supplied message");
        assertNull(captured.getOrigin(), "WarnStatus origin should be null when the ContextAwareImpl origin is null");
    }

    /**
     * Parameterised test that runs the same verification logic for both empty
     * and {@code null} messages. Demonstrates the use of JUnit‑5's
     * {@code @NullAndEmptySource}.
     */
    @ParameterizedTest(name = "addWarn with message=''{0}''")
    @NullAndEmptySource
    void addWarn_nullAndEmptyMessage(String msg) {
        // GIVEN – msg is either null or empty (provided by the source)
        // WHEN – the call must not throw.
        assertDoesNotThrow(() -> contextAware.addWarn(msg));
        // THEN – a WarnStatus is still added.
        ArgumentCaptor<WarnStatus> captor = ArgumentCaptor.forClass(WarnStatus.class);
        verify(mockStatusManager, times(1)).add(captor.capture());
        WarnStatus captured = captor.getValue();
        assertEquals(msg, captured.getMessage(), "WarnStatus message should be exactly the supplied value (null or empty)");
        assertEquals(DEFAULT_ORIGIN, captured.getOrigin(), "Origin should stay the default one");
        // Reset mock for the next parameter iteration.
        clearInvocations(mockStatusManager);
    }
}
