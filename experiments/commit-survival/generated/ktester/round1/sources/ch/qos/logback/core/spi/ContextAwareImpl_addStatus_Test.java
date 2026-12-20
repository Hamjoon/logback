package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addStatus_Test {

    /**
     * System.out capture utilities
     */
    private final PrintStream originalOut = System.out;

    private ByteArrayOutputStream outContent;

    /**
     * Mocks
     */
    @Mock
    Context mockContext;

    @Mock
    StatusManager mockStatusManager;

    @Mock
    Status mockStatus;

    /**
     * Object used as the origin for the ContextAwareImpl instance
     */
    private final Object origin = new Object();

    /**
     * Instance under test
     */
    private ContextAwareImpl target;

    @BeforeEach
    void setupBeforeEach() {
        // Redirect System.out to a buffer
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
        // NOTE: Stubbing of mockContext.getStatusManager() is now performed
        // in each test that actually needs it, to avoid unnecessary stubbings.
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore original System.out to avoid side‑effects on other tests
        System.setOut(originalOut);
    }

    /**
     * --------------------------------------------------------------------
     *  Test that when the Context is null the method prints a warning only
     *  on the first invocation and does not interact with the supplied
     *  Status object.
     * --------------------------------------------------------------------
     */
    @Test
    void addStatus_withoutContext_printsWarningOnce() {
        // Arrange: ContextAwareImpl with a null context
        target = new ContextAwareImpl(null, origin);
        // Act: first call
        target.addStatus(mockStatus);
        String firstOutput = outContent.toString().trim();
        // Assert: warning printed
        assertTrue(firstOutput.contains("LOGBACK: No context given for"), "Expected warning message on first call");
        // Reset capture for the second call
        outContent.reset();
        // Act: second call
        target.addStatus(mockStatus);
        String secondOutput = outContent.toString().trim();
        // Assert: no additional warning printed
        assertEquals("", secondOutput, "No warning should be printed on subsequent calls");
        // Verify that the status was never handed to a StatusManager
        verifyNoInteractions(mockStatus);
    }

    /**
     * --------------------------------------------------------------------
     *  Test that when a non‑null Context with a non‑null StatusManager is
     *  provided, the status is delegated to the manager.
     * --------------------------------------------------------------------
     */
    @Test
    void addStatus_withContextAndStatusManager_delegatesToManager() {
        // Arrange
        target = new ContextAwareImpl(mockContext, origin);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Act
        target.addStatus(mockStatus);
        // Assert
        verify(mockStatusManager, times(1)).add(mockStatus);
    }

    /**
     * --------------------------------------------------------------------
     *  Test that when a non‑null Context has a null StatusManager, the
     *  method simply returns without throwing and without interacting with
     *  the StatusManager (since it is absent).
     * --------------------------------------------------------------------
     */
    @Test
    void addStatus_withContextButNullStatusManager_doesNothing() {
        // Arrange
        target = new ContextAwareImpl(mockContext, origin);
        when(mockContext.getStatusManager()).thenReturn(null);
        // Act & Assert: no exception should be thrown
        assertDoesNotThrow(() -> target.addStatus(mockStatus));
        // Verify that no interaction with a (non‑existent) manager occurs
        verifyNoInteractions(mockStatusManager);
    }

    /* --------------------------------------------------------------------- *
     *  1. Context == null – first invocation prints warning and does nothing *
     * --------------------------------------------------------------------- */
    @Test
    void addStatus_withoutContext_firstCall_printsWarningAndIgnoresStatus() {
        target = new ContextAwareImpl(null, origin);
        // first call – should emit warning
        target.addStatus(mockStatus);
        String output = outContent.toString().trim();
        assertTrue(output.contains("LOGBACK: No context given for"), "Expected warning on first invocation when context is null");
        // verify that no interaction with a StatusManager (none exists)
        verifyNoInteractions(mockStatus);
    }

    /* --------------------------------------------------------------------- *
     *  2. Context == null – subsequent invocations suppress warning          *
     * --------------------------------------------------------------------- */
    @Test
    void addStatus_withoutContext_subsequentCalls_suppressWarning() {
        target = new ContextAwareImpl(null, origin);
        // first call to set the internal counter
        target.addStatus(mockStatus);
        outContent.reset();
        // second call – no warning expected
        target.addStatus(mockStatus);
        assertEquals("", outContent.toString(), "No warning should be printed on subsequent invocations");
        verifyNoInteractions(mockStatus);
    }

    /* --------------------------------------------------------------------- *
     *  3. Context present, StatusManager == null – method is a no‑op         *
     * --------------------------------------------------------------------- */
    @Test
    void addStatus_withContext_nullStatusManager_doesNothing() {
        target = new ContextAwareImpl(mockContext, origin);
        when(mockContext.getStatusManager()).thenReturn(null);
        assertDoesNotThrow(() -> target.addStatus(mockStatus), "Method should not throw when StatusManager is null");
        verifyNoInteractions(mockStatusManager);
    }

    /* --------------------------------------------------------------------- *
     *  5. Null status with non‑null Context & non‑null StatusManager        *
     * --------------------------------------------------------------------- */
    @Test
    void addStatus_nullStatus_withContextAndStatusManager_forwardsNull() {
        target = new ContextAwareImpl(mockContext, origin);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Pass a literal null – the method does not guard against it
        target.addStatus(null);
        verify(mockStatusManager, times(1)).add((Status) null);
    }

    /* --------------------------------------------------------------------- *
     *  6. Null status with null Context – first invocation prints warning   *
     * --------------------------------------------------------------------- */
    @Test
    void addStatus_nullStatus_withoutContext_firstCall_printsWarning() {
        target = new ContextAwareImpl(null, origin);
        target.addStatus(null);
        String output = outContent.toString().trim();
        assertTrue(output.contains("LOGBACK: No context given for"), "Warning must be printed even when the status argument is null");
        verifyNoInteractions(mockStatus);
    }

    /* --------------------------------------------------------------------- *
     *  7. Null status with null Context – subsequent invocations suppress   *
     * --------------------------------------------------------------------- */
    @Test
    void addStatus_nullStatus_withoutContext_subsequentCalls_suppressWarning() {
        target = new ContextAwareImpl(null, origin);
        // prime the warning counter
        target.addStatus(null);
        outContent.reset();
        // second call – no output expected
        target.addStatus(null);
        assertEquals("", outContent.toString(), "No warning should be printed after the first null‑context call");
        verifyNoInteractions(mockStatus);
    }

    /* --------------------------------------------------------------------- *
     *  8. Set context after a previous null‑context warning                 *
     * --------------------------------------------------------------------- */
    @Test
    void addStatus_setContextAfterWarning_noAdditionalWarning_andDelegates() {
        // start with null context to trigger the warning
        target = new ContextAwareImpl(null, origin);
        target.addStatus(mockStatus);
        assertTrue(outContent.toString().contains("LOGBACK: No context given for"), "Initial warning must be printed");
        // reset output capture before the next step
        outContent.reset();
        // now attach a proper context
        target.setContext(mockContext);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // call addStatus again – should *not* print a warning and should delegate
        target.addStatus(mockStatus);
        assertEquals("", outContent.toString(), "No warning should be printed after context has been set");
        verify(mockStatusManager, times(1)).add(mockStatus);
    }

    /* --------------------------------------------------------------------- *
     *  9. StatusManager.add throws RuntimeException – it propagates          *
     * --------------------------------------------------------------------- */
    @Test
    void addStatus_statusManagerThrowsRuntimeException_propagates() {
        target = new ContextAwareImpl(mockContext, origin);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        doThrow(new RuntimeException("boom")).when(mockStatusManager).add(any(Status.class));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> target.addStatus(new ErrorStatus("msg", new Object())), "Exception from StatusManager.add must propagate");
        assertEquals("boom", ex.getMessage());
    }

    /* --------------------------------------------------------------------- *
     * 10. Context.getStatusManager throws RuntimeException – it propagates   *
     * --------------------------------------------------------------------- */
    @Test
    void addStatus_contextThrowsRuntimeException_propagates() {
        target = new ContextAwareImpl(mockContext, origin);
        when(mockContext.getStatusManager()).thenThrow(new RuntimeException("ctxBoom"));
        RuntimeException ex = assertThrows(RuntimeException.class, () -> target.addStatus(new InfoStatus("msg", new Object())), "Exception from Context.getStatusManager must propagate");
        assertEquals("ctxBoom", ex.getMessage());
    }

    /* --------------------------------------------------------------------- *
     * 11. StatusManager.add throws NullPointerException – it propagates       *
     * --------------------------------------------------------------------- */
    @Test
    void addStatus_statusManagerThrowsNullPointerException_propagates() {
        target = new ContextAwareImpl(mockContext, origin);
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        doThrow(new NullPointerException("np")).when(mockStatusManager).add(any(Status.class));
        NullPointerException ex = assertThrows(NullPointerException.class, () -> target.addStatus(new WarnStatus("msg", new Object())), "NullPointerException from StatusManager.add must propagate");
        assertEquals("np", ex.getMessage());
    }
}
