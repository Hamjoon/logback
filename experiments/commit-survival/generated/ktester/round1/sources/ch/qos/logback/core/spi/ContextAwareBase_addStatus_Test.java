package ch.qos.logback.core.spi;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.*;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_addStatus_Test {

    private ContextAwareBase subject;

    @Mock
    private Context mockContext;

    @Mock
    private StatusManager mockStatusManager;

    @Mock
    private Status mockStatus;

    private static PrintStream originalOut;

    private ByteArrayOutputStream outContent;

    @BeforeAll
    static void setupBeforeAll() {
        // Preserve the original System.out so we can restore it later
        originalOut = System.out;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks and the class under test
        MockitoAnnotations.openMocks(this);
        // uses default constructor
        subject = new ContextAwareBase();
        // Prepare a fresh capture stream for System.out
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore System.out after each test to avoid side‑effects
        System.setOut(originalOut);
    }

    @Test
    void addStatus_whenContextIsNull_printsWarningOnceAndDoesNotAdd() {
        // Given: subject with no context (default state)
        assertNull(subject.getContext());
        // When: first call
        subject.addStatus(mockStatus);
        // Then: warning printed once
        String firstOutput = outContent.toString().trim();
        assertTrue(firstOutput.contains("LOGBACK: No context given for"), "Expected warning about missing context on first call");
        // Reset capture for second call
        outContent.reset();
        // When: second call with same null context
        subject.addStatus(mockStatus);
        // Then: no additional warning printed
        assertEquals("", outContent.toString(), "No warning should be printed on subsequent calls when context is still null");
    }

    @Test
    void addStatus_whenContextHasStatusManager_delegatesToStatusManager() {
        // Given: a context that returns a non‑null StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        subject.setContext(mockContext);
        // When: addStatus is invoked
        subject.addStatus(mockStatus);
        // Then: the status is added to the manager
        verify(mockStatusManager, times(1)).add(mockStatus);
    }

    @Test
    void addStatus_whenContextHasNullStatusManager_doesNothing() {
        // Given: a context that returns null for getStatusManager()
        when(mockContext.getStatusManager()).thenReturn(null);
        subject.setContext(mockContext);
        // When: addStatus is invoked
        subject.addStatus(mockStatus);
        // Then: no interaction with a status manager (there is none)
        // Verify that no exception is thrown and nothing else happens
        verifyNoInteractions(mockStatus);
    }

    @Test
    void addStatus_withNullStatus_argument_delegatesWhenManagerPresent() {
        // Given: a context with a non‑null StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        subject.setContext(mockContext);
        // When: null status is passed
        subject.addStatus(null);
        // Then: manager.add(null) is invoked exactly once
        verify(mockStatusManager, times(1)).add((Status) null);
    }

    @Test
    void addStatus_warningPrintedOnlyOnceEvenAfterContextIsSet() {
        // First call with null context – should print warning
        subject.addStatus(mockStatus);
        String firstWarning = outContent.toString();
        assertTrue(firstWarning.contains("LOGBACK: No context given for"), "First call should emit the no‑context warning");
        // Reset output capture
        outContent.reset();
        // Supply a valid context with a status manager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        subject.setContext(mockContext);
        // Second call – should NOT print warning and should delegate
        subject.addStatus(new WarnStatus("second", this));
        assertEquals("", outContent.toString(), "No warning should be printed after a context has been set");
        verify(mockStatusManager, times(1)).add(any(Status.class));
    }

    @Test
    void addStatus_whenStatusManagerAddThrows_propagatesException() {
        // Given: context with a manager that throws on add()
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        doThrow(new RuntimeException("manager failure")).when(mockStatusManager).add(any(Status.class));
        subject.setContext(mockContext);
        // When/Then: exception propagates
        RuntimeException ex = assertThrows(RuntimeException.class, () -> subject.addStatus(new InfoStatus("msg", this)));
        assertEquals("manager failure", ex.getMessage());
    }

    @Test
    void addStatus_whenContextGetStatusManagerThrows_propagatesException() {
        // Given: context whose getStatusManager() throws
        when(mockContext.getStatusManager()).thenThrow(new RuntimeException("context failure"));
        subject.setContext(mockContext);
        // When/Then: exception propagates
        RuntimeException ex = assertThrows(RuntimeException.class, () -> subject.addStatus(new WarnStatus("oops", this)));
        assertEquals("context failure", ex.getMessage());
    }

    @Test
    void addStatus_nullStatus_andManagerThrows_propagatesException() {
        // Given: context with a manager that throws on add(null)
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        doThrow(new RuntimeException("manager null failure")).when(mockStatusManager).add((Status) null);
        subject.setContext(mockContext);
        // When/Then: exception propagates
        RuntimeException ex = assertThrows(RuntimeException.class, () -> subject.addStatus(null));
        assertEquals("manager null failure", ex.getMessage());
    }

    @Test
    void addStatus_contextProxyThrowsOnSecondGetStatusManagerCall() {
        // First call: context returns a valid manager, second call throws
        when(mockContext.getStatusManager()).thenReturn(// first invocation
        mockStatusManager).thenThrow(// second invocation
        new RuntimeException("second call"));
        subject.setContext(mockContext);
        // First invocation should succeed
        subject.addStatus(new ErrorStatus("first", this));
        verify(mockStatusManager, times(1)).add(any(Status.class));
        // Reset interactions to focus on the second call
        reset(mockStatusManager);
        outContent.reset();
        // Second invocation should propagate the RuntimeException from getStatusManager()
        RuntimeException ex = assertThrows(RuntimeException.class, () -> subject.addStatus(new ErrorStatus("second", this)));
        assertEquals("second call", ex.getMessage());
        // Ensure that manager.add was never called for the failing second call
        verifyNoInteractions(mockStatusManager);
    }
}
