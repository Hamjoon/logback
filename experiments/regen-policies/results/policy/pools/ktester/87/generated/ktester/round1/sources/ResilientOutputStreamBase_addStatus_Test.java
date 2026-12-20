package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.OutputStream;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_addStatus_Test {

    // System.out capture utilities
    private final PrintStream originalOut = System.out;

    private ByteArrayOutputStream outContent;

    // The concrete test instance
    private TestResilientOutputStreamBase ros;

    @Mock
    private Context mockContext;

    @Mock
    private StatusManager mockStatusManager;

    @Mock
    private Status mockStatus;

    // -----------------------------------------------------------------------
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        String getDescription() {
            return "TestResilientOutputStreamBase";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // For the purpose of these tests we never actually write, so a dummy
            // ByteArrayOutputStream is sufficient.
            return new ByteArrayOutputStream();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (MockitoExtension already does this, but we also keep a reference)
        MockitoAnnotations.openMocks(this);
        // Create a fresh instance for each test
        ros = new TestResilientOutputStreamBase();
        // Prepare System.out capture
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore original System.out
        System.setOut(originalOut);
    }

    /**
     * When the ResilientOutputStreamBase has no Context set, the method should
     * emit a warning only on the first invocation and otherwise do nothing.
     */
    @Test
    void addStatus_withoutContext_emitsSingleWarning() {
        // Ensure context is null (default state)
        assertNull(ros.getContext());
        // First call – should print warning
        ros.addStatus(mockStatus);
        String firstOutput = outContent.toString().trim();
        assertTrue(firstOutput.contains("LOGBACK: No context given for"), "Expected warning message on first call");
        // Reset capture for second call
        outContent.reset();
        // Second call – should NOT print another warning
        ros.addStatus(mockStatus);
        assertEquals("", outContent.toString(), "No warning should be printed after the first call");
    }

    /**
     * When a Context with a non‑null StatusManager is present, the status should be
     * delegated to the manager exactly once.
     */
    @Test
    void addStatus_withContextAndStatusManager_delegatesToStatusManager() {
        // Arrange: Context returns a mock StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        ros.setContext(mockContext);
        // Act
        ros.addStatus(mockStatus);
        // Assert
        verify(mockStatusManager, times(1)).add(mockStatus);
    }

    /**
     * When a Context is present but its StatusManager is null, addStatus should
     * simply return without throwing an exception.
     */
    @Test
    void addStatus_withContextAndNullStatusManager_doesNothing() {
        // Arrange: Context returns null for StatusManager
        when(mockContext.getStatusManager()).thenReturn(null);
        ros.setContext(mockContext);
        // Act & Assert – no exception should be thrown
        assertDoesNotThrow(() -> ros.addStatus(mockStatus));
        // Verify that no interaction with a StatusManager occurred
        verifyNoInteractions(mockStatusManager);
    }

    /**
     * When a non‑null Context with a non‑null StatusManager is set and a {@code null}
     * {@link Status} is supplied, the method should propagate the
     * {@link NullPointerException} thrown by {@code StatusManager.add(null)}.
     *
     * <p>The mock {@link StatusManager} is configured to throw the exception
     * explicitly, mirroring the behaviour of the real implementation.</p>
     */
    @Test
    void addStatus_withContextAndNullStatus_throwsNullPointerException() {
        // Arrange: Context returns a mock StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        ros.setContext(mockContext);
        // Configure the mock to throw NPE when add(null) is invoked
        doThrow(new NullPointerException("Status must not be null")).when(mockStatusManager).add((Status) null);
        // Act & Assert
        NullPointerException npe = assertThrows(NullPointerException.class, () -> ros.addStatus(null), "Expected NullPointerException when adding a null Status");
        // Optional: verify the exception message (helps guard against accidental changes)
        assertEquals("Status must not be null", npe.getMessage());
        // Verify that the StatusManager was indeed called with a null argument
        verify(mockStatusManager, times(1)).add((Status) null);
    }
}
