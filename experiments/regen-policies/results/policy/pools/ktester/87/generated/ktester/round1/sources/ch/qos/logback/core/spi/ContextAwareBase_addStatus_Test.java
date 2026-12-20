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
     * Instance under test
     */
    private ContextAwareBase contextAware;

    /**
     * Mocks
     */
    @Mock
    private Context mockContext;

    @Mock
    private StatusManager mockStatusManager;

    @Mock
    private Status mockStatus;

    /**
     * Capture System.out for the “no‑context” warning
     */
    private static final PrintStream ORIGINAL_OUT = System.out;

    private static ByteArrayOutputStream outContent;

    @BeforeEach
    void setupBeforeEach() {
        // initialise mocks (handled by MockitoExtension) and the object under test
        contextAware = new ContextAwareBase();
        // reset System.out capture
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void teardownAfterEach() {
        // restore original System.out to avoid side‑effects on other tests
        System.setOut(ORIGINAL_OUT);
    }

    @Test
    void addStatus_whenContextIsNull_printsWarningOnlyFirstTime() {
        // context is null by default – first invocation should print a warning
        contextAware.addStatus(mockStatus);
        String firstCallOutput = outContent.toString().trim();
        assertTrue(firstCallOutput.contains("LOGBACK: No context given for"), "First call should produce a warning");
        // reset capture and invoke again – no further warning expected
        outContent.reset();
        contextAware.addStatus(mockStatus);
        assertEquals("", outContent.toString(), "Subsequent calls must not produce another warning");
    }

    @Test
    void addStatus_whenContextHasStatusManager_delegatesToStatusManager() {
        // arrange: context returns a non‑null StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        contextAware.setContext(mockContext);
        // act
        contextAware.addStatus(mockStatus);
        // assert: the status manager receives the status exactly once
        verify(mockStatusManager, times(1)).add(mockStatus);
    }

    @Test
    void addStatus_whenContextHasNullStatusManager_doesNothing() {
        // arrange: context returns null StatusManager
        when(mockContext.getStatusManager()).thenReturn(null);
        contextAware.setContext(mockContext);
        // act – should not throw and must not interact with a null manager
        assertDoesNotThrow(() -> contextAware.addStatus(mockStatus));
        // verify that no interaction with a status manager happened
        verifyNoInteractions(mockStatusManager);
    }

    @Test
    void addStatus_whenContextIsNull_subsequentCallsDoNotPrintWarning() {
        // First call – prints warning
        contextAware.addStatus(new InfoStatus("msg", new Object()));
        assertTrue(outContent.toString().contains("LOGBACK: No context given for"), "First call must emit warning");
        // Second call – no warning
        outContent.reset();
        contextAware.addStatus(new WarnStatus("msg", new Object()));
        assertEquals("", outContent.toString(), "Subsequent calls must not emit another warning");
    }

    @Test
    void addStatus_nullStatusWithNullContext_firstInvocationPrintsWarning() {
        // status argument is null, context is still null
        contextAware.addStatus(null);
        String output = outContent.toString().trim();
        assertTrue(output.contains("LOGBACK: No context given for"), "Warning must be printed even when status is null");
        // No interaction with any status manager (none exists)
        verifyNoInteractions(mockStatusManager);
    }

    @Test
    void addStatus_nullStatusWithNonNullContextAndManager_forwardsNull() {
        // arrange: valid context and status manager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        contextAware.setContext(mockContext);
        // act: pass null status
        contextAware.addStatus(null);
        // assert: manager receives a null argument exactly once
        verify(mockStatusManager, times(1)).add((Status) null);
    }

    @Test
    void addStatus_withWarnStatus_delegatesCorrectly() {
        WarnStatus warnStatus = new WarnStatus("warn", new Object());
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        contextAware.setContext(mockContext);
        contextAware.addStatus(warnStatus);
        verify(mockStatusManager, times(1)).add(warnStatus);
    }

    @Test
    void addStatus_statusManagerThrowsRuntimeException_exceptionPropagates() {
        // arrange: context with manager that throws
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        doThrow(new RuntimeException("boom")).when(mockStatusManager).add(any(Status.class));
        contextAware.setContext(mockContext);
        // act & assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> contextAware.addStatus(new ErrorStatus("error", new Object())));
        assertEquals("boom", ex.getMessage());
    }

    @Test
    void addStatus_contextSetAfterPreviousNullContextWarning_noWarningPrintedAgain() {
        // 1st call: null context → warning printed
        contextAware.addStatus(new InfoStatus("msg", new Object()));
        assertTrue(outContent.toString().contains("LOGBACK: No context given for"), "First call must emit warning");
        // Reset capture before second call
        outContent.reset();
        // 2nd call: set a proper context + manager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        contextAware.setContext(mockContext);
        // Act: second call should NOT print warning and must delegate
        contextAware.addStatus(new InfoStatus("msg2", new Object()));
        // Assert: no warning printed
        assertEquals("", outContent.toString(), "No warning should be printed after context is set");
        // Verify delegation
        verify(mockStatusManager, times(1)).add(any(InfoStatus.class));
    }

    @Test
    void addStatus_contextGetStatusManagerThrowsRuntimeException_exceptionPropagates() {
        // arrange: context.getStatusManager() throws
        when(mockContext.getStatusManager()).thenThrow(new RuntimeException("ctx boom"));
        contextAware.setContext(mockContext);
        // act & assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> contextAware.addStatus(new InfoStatus("msg", new Object())));
        assertEquals("ctx boom", ex.getMessage());
    }

    @Test
    void addStatus_contextGetStatusManagerThrowsError_errorPropagates() {
        // arrange: context.getStatusManager() throws an Error
        when(mockContext.getStatusManager()).thenThrow(new AssertionError("assert"));
        contextAware.setContext(mockContext);
        // act & assert
        AssertionError err = assertThrows(AssertionError.class, () -> contextAware.addStatus(new WarnStatus("warn", new Object())));
        assertEquals("assert", err.getMessage());
    }
}
