package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addStatus_Test {

    // -----------------------------------------------------------------------
    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    @Mock
    Status mockStatus;

    // the object that will be used as the origin – any non‑null object works
    private final Object origin = new Object();

    ContextAwareImpl contextAware;

    @BeforeEach
    void setupBeforeEach() {
        // By default we let the context return a mock StatusManager.
        // Individual tests can override this behaviour.
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // The instance under test will be created with a non‑null context.
        // Tests that need a null context will create their own instance.
        contextAware = new ContextAwareImpl(mockContext, origin);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mock interactions to keep tests independent.
        reset(mockContext, mockStatusManager, mockStatus);
    }

    @Test
    void addStatus_whenContextIsNull_printsWarningAndReturns() {
        // Arrange: create an instance with a null context
        ContextAwareImpl ca = new ContextAwareImpl(null, origin);
        ByteArrayOutputStream outContent = new ByteArrayOutputStream();
        PrintStream originalOut = System.out;
        System.setOut(new PrintStream(outContent));
        try {
            // Act
            ca.addStatus(mockStatus);
        } finally {
            // Restore original System.out regardless of test outcome
            System.setOut(originalOut);
        }
        // Assert: warning message was printed exactly once
        String expected = "LOGBACK: No context given for " + ca;
        assertTrue(outContent.toString().contains(expected), "Expected warning message to be printed to System.out");
        // No interaction with the status (as there is no context)
        verifyNoInteractions(mockStatus);
    }

    @Test
    void addStatus_whenStatusManagerIsNull_doesNothing() {
        // Arrange: make the context return null for getStatusManager()
        when(mockContext.getStatusManager()).thenReturn(null);
        // Act
        contextAware.addStatus(mockStatus);
        // Assert: status manager was not called, and no exception was thrown
        verify(mockContext, times(1)).getStatusManager();
        verifyNoInteractions(mockStatusManager);
        verifyNoInteractions(mockStatus);
    }

    @Test
    void addStatus_whenStatusManagerPresent_delegatesAdd() {
        // Arrange: context already returns mockStatusManager (default setup)
        // Act
        contextAware.addStatus(mockStatus);
        // Assert: the status is added exactly once
        verify(mockContext, times(1)).getStatusManager();
        verify(mockStatusManager, times(1)).add(mockStatus);
        verifyNoMoreInteractions(mockStatusManager);
    }

    /**
     * Group: Context null handling – first invocation.
     * Verifies that the warning is printed only on the first call.
     */
    @Test
    void addStatus_contextNull_firstInvocationPrintsWarning_secondInvocationSilent() {
        ContextAwareImpl ca = new ContextAwareImpl(null, origin);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        PrintStream original = System.out;
        System.setOut(new PrintStream(out));
        try {
            // first call – should emit warning
            ca.addStatus(mockStatus);
            // second call – should NOT emit another warning
            ca.addStatus(mockStatus);
        } finally {
            System.setOut(original);
        }
        String output = out.toString();
        String expected = "LOGBACK: No context given for " + ca;
        // The warning must appear exactly once
        assertEquals(1, output.split(expected, -1).length - 1, "Warning should be printed only on the first invocation");
    }

    /**
     * Group: Null status with non‑null context and manager.
     * The underlying StatusManager.add(null) throws NullPointerException,
     * which must propagate.
     */
    @Test
    void addStatus_nullStatus_statusManagerThrowsNPE_propagatesException() {
        // Stub the manager to throw NPE when a null status is added
        doThrow(new NullPointerException("status is null")).when(mockStatusManager).add((Status) null);
        // Act & Assert
        NullPointerException thrown = assertThrows(NullPointerException.class, () -> contextAware.addStatus(null), "Expected NullPointerException when adding a null status");
        assertEquals("status is null", thrown.getMessage());
        // Verify the interaction chain
        verify(mockContext, times(1)).getStatusManager();
        verify(mockStatusManager, times(1)).add((Status) null);
    }

    /**
     * Group: Null status with non‑null context and manager that validates null.
     * The manager throws IllegalArgumentException for a null status.
     */
    @Test
    void addStatus_nullStatus_statusManagerRejectsNull_propagatesIllegalArgumentException() {
        doThrow(new IllegalArgumentException("null not allowed")).when(mockStatusManager).add((Status) null);
        IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> contextAware.addStatus(null), "Expected IllegalArgumentException when manager rejects null status");
        assertEquals("null not allowed", thrown.getMessage());
        verify(mockContext, times(1)).getStatusManager();
        verify(mockStatusManager, times(1)).add((Status) null);
    }

    /**
     * Group: Context.getStatusManager throws runtime exception.
     * The exception must bubble up unchanged.
     */
    @Test
    void addStatus_contextGetStatusManagerThrowsRuntimeException_propagates() {
        RuntimeException runtimeEx = new RuntimeException("boom");
        when(mockContext.getStatusManager()).thenThrow(runtimeEx);
        InfoStatus status = new InfoStatus("msg", new Object());
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> contextAware.addStatus(status), "Expected the RuntimeException from Context#getStatusManager to propagate");
        assertSame(runtimeEx, thrown);
    }

    /**
     * Group: StatusManager.add throws unexpected exception.
     * Any unchecked exception from the manager should be propagated.
     */
    @Test
    void addStatus_statusManagerAddThrowsIllegalStateException_propagates() {
        IllegalStateException illegalState = new IllegalStateException("add failed");
        doThrow(illegalState).when(mockStatusManager).add(any(Status.class));
        WarnStatus status = new WarnStatus("warn", new Object());
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> contextAware.addStatus(status), "Expected IllegalStateException from StatusManager.add to propagate");
        assertSame(illegalState, thrown);
        verify(mockContext, times(1)).getStatusManager();
        verify(mockStatusManager, times(1)).add(status);
    }
}
