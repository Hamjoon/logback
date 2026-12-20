package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.OutputStream;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_addStatus_Test {

    /**
     * The object under test – a minimal concrete subclass of the abstract class.
     */
    private ResilientOutputStreamBase subject;

    /**
     * Mocks used in the tests.
     */
    @Mock
    private Context mockContext;

    @Mock
    private StatusManager mockStatusManager;

    @Mock
    private Status mockStatus;

    /**
     * Capture of System.out for the “no‑context” warning test.
     */
    private final ByteArrayOutputStream sysOutCapture = new ByteArrayOutputStream();

    private PrintStream originalSysOut;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise Mockito annotations (needed because we use field injection with @Mock).
        // (MockitoExtension already does this, but keeping the explicit call for clarity.)
        // MockitoAnnotations.openMocks(this);
        // Reset the System.out capture buffer.
        sysOutCapture.reset();
        // Create a tiny concrete implementation of the abstract class.
        subject = new ResilientOutputStreamBase() {

            @Override
            String getDescription() {
                return "TestResilientOutputStreamBase";
            }

            @Override
            OutputStream openNewOutputStream() {
                // Not needed for the addStatus tests.
                return null;
            }
        };
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original System.out if we replaced it.
        if (originalSysOut != null) {
            System.setOut(originalSysOut);
            originalSysOut = null;
        }
    }

    /**
     * When the {@code Context} is not set, {@code addStatus} must not attempt to
     * add the status to a {@link StatusManager}. It should simply return after
     * printing a one‑time warning to {@code System.out}.
     */
    @Test
    void addStatus_withoutContext_doesNotCallStatusManager_andPrintsWarningOnce() {
        // Arrange – ensure the subject has no context.
        subject.setContext(null);
        // Capture System.out to verify the warning message.
        originalSysOut = System.out;
        System.setOut(new PrintStream(sysOutCapture));
        // Act – invoke the method twice to verify the warning is printed only once.
        subject.addStatus(mockStatus);
        subject.addStatus(mockStatus);
        // Assert – the warning text appears exactly once.
        String output = sysOutCapture.toString();
        String expectedFragment = "LOGBACK: No context given for";
        assertTrue(output.contains(expectedFragment), "Expected warning about missing context to be printed");
        // The warning should appear only once even though we called the method twice.
        assertEquals(1, output.split(expectedFragment, -1).length - 1, "Warning should be printed only on the first invocation");
        // Verify that no interaction with the mock status manager (or any mock) occurred.
        verifyNoInteractions(mockStatus);
    }

    /**
     * When a {@code Context} with a non‑null {@link StatusManager} is present,
     * {@code addStatus} must delegate the status to the manager.
     */
    @Test
    void addStatus_withContextAndStatusManager_delegatesToStatusManager() {
        // Arrange – wire the mock context to return the mock status manager.
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        subject.setContext(mockContext);
        // Act
        subject.addStatus(mockStatus);
        // Assert – the status manager receives exactly one call with the same status.
        verify(mockContext, times(1)).getStatusManager();
        verify(mockStatusManager, times(1)).add(mockStatus);
        verifyNoMoreInteractions(mockStatusManager);
    }

    /**
     * When a {@code Context} is present but its {@link StatusManager} is {@code null},
     * {@code addStatus} should simply return without throwing an exception.
     */
    @Test
    void addStatus_withContextButNullStatusManager_doesNothing() {
        // Arrange – context returns null for getStatusManager().
        when(mockContext.getStatusManager()).thenReturn(null);
        subject.setContext(mockContext);
        // Act – should not throw.
        assertDoesNotThrow(() -> subject.addStatus(mockStatus));
        // Assert – no interaction with the mock status (since there is no manager).
        verify(mockContext, times(1)).getStatusManager();
        verifyNoInteractions(mockStatus);
    }

    /**
     * Passing a {@code null} {@link Status} must still be delegated to the
     * {@link StatusManager} (the manager may accept null). No warning should be printed.
     */
    @Test
    void addStatus_nullStatus_delegatesToStatusManager() {
        // Arrange
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        subject.setContext(mockContext);
        // Act
        subject.addStatus(null);
        // Assert
        verify(mockContext, times(1)).getStatusManager();
        // Cast null to Status to disambiguate the overloaded add method.
        verify(mockStatusManager, times(1)).add((Status) null);
        verifyNoMoreInteractions(mockStatusManager);
    }

    /**
     * If the {@link StatusManager} throws an unchecked exception, {@code addStatus}
     * must not catch it – the exception should propagate to the caller.
     */
    @Test
    void addStatus_statusManagerThrowsRuntimeException_propagates() {
        // Arrange
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        doThrow(new RuntimeException("boom")).when(mockStatusManager).add(mockStatus);
        subject.setContext(mockContext);
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> subject.addStatus(mockStatus));
        assertEquals("boom", ex.getMessage());
        verify(mockContext, times(1)).getStatusManager();
        verify(mockStatusManager, times(1)).add(mockStatus);
    }

    /**
     * If {@link Context#getStatusManager()} throws an unchecked exception,
     * {@code addStatus} must let it bubble up.
     */
    @Test
    void addStatus_contextGetStatusManagerThrowsRuntimeException_propagates() {
        // Arrange
        when(mockContext.getStatusManager()).thenThrow(new RuntimeException("ctx-bang"));
        subject.setContext(mockContext);
        // Act & Assert
        RuntimeException ex = assertThrows(RuntimeException.class, () -> subject.addStatus(mockStatus));
        assertEquals("ctx-bang", ex.getMessage());
        verify(mockContext, times(1)).getStatusManager();
        verifyNoInteractions(mockStatusManager);
    }

    /**
     * Multiple successive invocations with a valid context and manager must forward
     * each status independently.
     */
    @Test
    void addStatus_multipleValidCalls_eachDelegated() {
        // Arrange
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        subject.setContext(mockContext);
        Status status1 = mock(Status.class);
        Status status2 = mock(Status.class);
        Status status3 = mock(Status.class);
        // Act
        subject.addStatus(status1);
        subject.addStatus(status2);
        subject.addStatus(status3);
        // Assert – each call results in a distinct add() on the manager.
        verify(mockContext, times(3)).getStatusManager();
        verify(mockStatusManager).add(status1);
        verify(mockStatusManager).add(status2);
        verify(mockStatusManager).add(status3);
        verifyNoMoreInteractions(mockStatusManager);
    }

    /**
     * Verify that the internal no‑context warning counter does not affect later
     * successful calls after the context is set.
     */
    @Test
    void addStatus_contextBecomesNonNullAfterPreviousNullCalls() {
        // ---- Phase 1: two calls with null context ----
        subject.setContext(null);
        originalSysOut = System.out;
        System.setOut(new PrintStream(sysOutCapture));
        // first – should print warning
        subject.addStatus(mockStatus);
        // second – no warning
        subject.addStatus(mockStatus);
        // ---- Phase 2: set a proper context and manager ----
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        subject.setContext(mockContext);
        // New status after context is available
        Status thirdStatus = mock(Status.class);
        subject.addStatus(thirdStatus);
        // ---- Assertions ----
        // Warning should appear exactly once.
        String output = sysOutCapture.toString();
        String expectedFragment = "LOGBACK: No context given for";
        assertTrue(output.contains(expectedFragment), "Warning should have been printed on first null‑context call");
        assertEquals(1, output.split(expectedFragment, -1).length - 1, "Warning must be printed only once despite multiple null‑context invocations");
        // No interaction with manager for the first two calls.
        verifyNoInteractions(mockStatusManager);
        // The third call must be delegated to the manager.
        verify(mockContext, times(1)).getStatusManager();
        verify(mockStatusManager, times(1)).add(thirdStatus);
        verifyNoMoreInteractions(mockStatusManager);
    }
}
