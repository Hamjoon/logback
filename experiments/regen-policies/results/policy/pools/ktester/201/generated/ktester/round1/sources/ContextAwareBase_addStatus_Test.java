package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.*;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_addStatus_Test {

    /**
     * Instance of the class under test.
     */
    private ContextAwareBase contextAware;

    /**
     * Captures anything written to {@code System.out}.
     */
    private final ByteArrayOutputStream sysOut = new ByteArrayOutputStream();

    /**
     * Original {@code System.out} so we can restore it after the tests.
     */
    private PrintStream originalSysOut;

    @Mock
    private Context mockContext;

    @Mock
    private StatusManager mockStatusManager;

    @Mock
    private Status mockStatus;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the default constructor.
        contextAware = new ContextAwareBase();
        // Redirect System.out to capture warning messages.
        originalSysOut = System.out;
        System.setOut(new PrintStream(sysOut));
        // Initialise mocks that are annotated with @Mock.
        MockitoAnnotations.openMocks(this);
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original System.out so other tests are not affected.
        System.setOut(originalSysOut);
        sysOut.reset();
    }

    @Test
    @DisplayName("addStatus does nothing and prints warning once when context is null")
    void addStatus_whenContextIsNull_printsWarningOnce() {
        // GIVEN – context is left as null (default state of ContextAwareBase)
        // WHEN – invoke addStatus twice with a dummy status
        contextAware.addStatus(mockStatus);
        contextAware.addStatus(mockStatus);
        // THEN – a warning should have been printed only on the first call
        String output = sysOut.toString().trim();
        assertTrue(output.contains("LOGBACK: No context given for"), "Expected warning about missing context to be printed");
        // Ensure the warning appears only once
        assertEquals(1, output.split("\n").length, "Warning about missing context should be printed only once");
    }

    @Test
    @DisplayName("addStatus forwards the status to the StatusManager when context is present")
    void addStatus_whenContextPresent_forwardsToStatusManager() {
        // GIVEN – a context with a non‑null StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        contextAware.setContext(mockContext);
        // WHEN – add a status
        contextAware.addStatus(mockStatus);
        // THEN – the status manager should receive exactly one add(...) call
        verify(mockStatusManager, times(1)).add(mockStatus);
    }

    @Test
    @DisplayName("addStatus does nothing when context is present but StatusManager is null")
    void addStatus_whenContextPresentButNoStatusManager_noException() {
        // GIVEN – a context whose getStatusManager() returns null
        when(mockContext.getStatusManager()).thenReturn(null);
        contextAware.setContext(mockContext);
        // WHEN – add a status (should be a no‑op, no exception)
        assertDoesNotThrow(() -> contextAware.addStatus(mockStatus));
        // THEN – verify that no interaction with a StatusManager occurred
        verifyNoInteractions(mockStatusManager);
    }

    @Test
    @DisplayName("addStatus with Context and StatusManager – InfoStatus is forwarded")
    void addStatus_WithContextAndStatusManager_infoStatusForwarded() {
        // GIVEN – a real InfoStatus instance and a context returning a mock StatusManager
        InfoStatus infoStatus = new InfoStatus("operation succeeded", contextAware);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        contextAware.setContext(mockContext);
        // WHEN – add the InfoStatus
        contextAware.addStatus(infoStatus);
        // THEN – the mock StatusManager receives exactly one add call with the same instance
        verify(mockStatusManager, times(1)).add(infoStatus);
    }

    @Test
    @DisplayName("addStatus with Context but no StatusManager – WarnStatus ignored")
    void addStatus_WithContextNoStatusManager_warnStatusIgnored() {
        // GIVEN – a WarnStatus and a context whose getStatusManager() returns null
        WarnStatus warnStatus = new WarnStatus("potential issue", contextAware);
        when(mockContext.getStatusManager()).thenReturn(null);
        contextAware.setContext(mockContext);
        // WHEN – add the WarnStatus (should be a silent no‑op)
        assertDoesNotThrow(() -> contextAware.addStatus(warnStatus));
        // THEN – ensure the mock StatusManager (which is never returned) is never interacted with
        verifyNoInteractions(mockStatusManager);
    }

    @Test
    @DisplayName("addStatus without Context – first call prints warning")
    void addStatus_NoContext_FirstCall_printsWarning() {
        // GIVEN – no context is set (default)
        // WHEN – first call with an ErrorStatus
        ErrorStatus errorStatus = new ErrorStatus("fatal error", contextAware);
        contextAware.addStatus(errorStatus);
        // THEN – warning printed exactly once, no interaction with StatusManager
        String output = sysOut.toString().trim();
        assertTrue(output.contains("LOGBACK: No context given for"), "Expected warning about missing context on first call");
        assertEquals(1, output.split("\n").length, "Warning should appear only once on the first invocation");
        verifyNoInteractions(mockStatusManager);
    }

    @Test
    @DisplayName("addStatus without Context – subsequent call does not print warning")
    void addStatus_NoContext_SubsequentCall_noWarning() {
        // GIVEN – first call to trigger the one‑time warning
        ErrorStatus first = new ErrorStatus("first error", contextAware);
        contextAware.addStatus(first);
        // Reset captured output so we can verify the second call independently
        sysOut.reset();
        // WHEN – second call while still having no context
        ErrorStatus second = new ErrorStatus("another fatal error", contextAware);
        contextAware.addStatus(second);
        // THEN – no additional warning should be printed
        String output = sysOut.toString().trim();
        assertTrue(output.isEmpty(), "No warning should be printed on subsequent calls when context remains null");
        // Also verify that the status was never forwarded to a StatusManager
        verifyNoInteractions(mockStatusManager);
    }

    @Test
    @DisplayName("addStatus propagates exception thrown by Context.getStatusManager()")
    void addStatus_ContextGetStatusManagerThrows_exceptionPropagates() {
        // GIVEN – a context whose getStatusManager() throws a RuntimeException
        when(mockContext.getStatusManager()).thenThrow(new RuntimeException("boom"));
        contextAware.setContext(mockContext);
        InfoStatus infoStatus = new InfoStatus("test", contextAware);
        // WHEN / THEN – the exception should bubble out of addStatus
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> contextAware.addStatus(infoStatus), "Expected RuntimeException from Context.getStatusManager() to propagate");
        assertEquals("boom", thrown.getMessage(), "Exception message should match the one thrown by the mock");
    }
}
