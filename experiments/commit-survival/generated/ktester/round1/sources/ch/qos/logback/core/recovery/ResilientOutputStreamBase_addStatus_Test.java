package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_addStatus_Test {

    @Mock
    private Context mockContext;

    @Mock
    private StatusManager mockStatusManager;

    @Mock
    private Status mockStatus;

    private TestResilientOutputStreamBase resilientStream;

    /**
     * Capture System.out for the “no context” warning.
     */
    private final PrintStream originalOut = System.out;

    private ByteArrayOutputStream outContent;

    @Mock
    private Status mockStatus1;

    @Mock
    private Status mockStatus2;

    @Mock
    private Status mockStatus3;

    @Mock
    private Status mockStatus4;

    @Mock
    private Status // used for the “null status” case
    mockStatusNull;

    @Mock
    private Status // used for manager‑exception case
    mockStatusException;

    @Mock
    private Status mockStatusA;

    @Mock
    private Status mockStatusB;

    @Mock
    private Status mockStatusAfterContext;

    @Mock
    private Status mockStatusCtxException;

    /**
     * Concrete implementation of the abstract class under test.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        String getDescription() {
            return "TestResilientOutputStreamBase";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // a harmless in‑memory stream – it will never actually be used in these tests
            return new ByteArrayOutputStream();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Prepare a fresh instance for each test.
        resilientStream = new TestResilientOutputStreamBase();
        // No default stubbing of mockContext.getStatusManager() here – each test that needs it
        // will provide its own stubbing to avoid UnnecessaryStubbingException.
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore System.out if it was redirected.
        System.setOut(originalOut);
        outContent = null;
    }

    /* -------------------------------------------------------------
     *  Helper to read the private field `noContextWarning`
     * ------------------------------------------------------------- */
    private int getNoContextWarning(ResilientOutputStreamBase instance) throws Exception {
        Field f = ResilientOutputStreamBase.class.getDeclaredField("noContextWarning");
        f.setAccessible(true);
        return (int) f.get(instance);
    }

    @Test
    void addStatus_whenContextIsNull_shouldPrintWarningAndDoNothing() throws Exception {
        // GIVEN – the ResilientOutputStreamBase has no context (default state)
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
        // WHEN
        resilientStream.addStatus(mockStatus1);
        // THEN – warning printed only once
        String output = outContent.toString();
        assertTrue(output.contains("LOGBACK: No context given for"), "Expected a warning about missing context on System.out");
        verifyNoInteractions(mockStatus1);
        verifyNoInteractions(mockStatusManager);
        assertEquals(1, getNoContextWarning(resilientStream), "noContextWarning should be incremented to 1");
    }

    @Test
    void addStatus_whenContextAndStatusManagerPresent_shouldDelegateToStatusManager() {
        // GIVEN – a context that supplies a non‑null StatusManager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        resilientStream.setContext(mockContext);
        // WHEN
        resilientStream.addStatus(mockStatus2);
        // THEN – the status is added exactly once
        verify(mockContext, times(1)).getStatusManager();
        verify(mockStatusManager, times(1)).add(mockStatus2);
        verifyNoMoreInteractions(mockStatusManager);
    }

    @Test
    void addStatus_whenContextPresentButStatusManagerNull_shouldDoNothing() {
        // GIVEN – a context whose getStatusManager() returns null
        when(mockContext.getStatusManager()).thenReturn(null);
        resilientStream.setContext(mockContext);
        // WHEN
        resilientStream.addStatus(mockStatus);
        // THEN – no exception and no interaction with a StatusManager
        verify(mockContext, times(1)).getStatusManager();
        // Since the manager is null, add should never be called
        verifyNoInteractions(mockStatusManager);
        // The status itself should also not be touched
        verifyNoInteractions(mockStatus);
    }

    @Test
    void addStatus_subsequentCallWhenContextIsNull_shouldNotPrintWarningAgain() throws Exception {
        // First call – triggers warning and increments counter
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
        resilientStream.addStatus(mockStatus1);
        assertTrue(outContent.toString().contains("LOGBACK: No context given for"));
        assertEquals(1, getNoContextWarning(resilientStream));
        // Reset capture for the second call
        outContent.reset();
        // Second call – same null context, no warning expected
        resilientStream.addStatus(mockStatus2);
        assertEquals("", outContent.toString(), "No warning should be printed on subsequent null‑context calls");
        assertEquals(2, getNoContextWarning(resilientStream), "noContextWarning should be incremented again");
        verifyNoInteractions(mockStatusManager);
    }

    @Test
    void addStatus_withNullStatus_andValidContext_shouldForwardNullToManager() {
        // GIVEN – context with non‑null manager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        resilientStream.setContext(mockContext);
        // WHEN – passing a literal null
        resilientStream.addStatus(null);
        // THEN – manager receives a null argument, no System.out output
        verify(mockContext, times(1)).getStatusManager();
        verify(mockStatusManager, times(1)).add((Status) null);
        // No warning printed – ensure System.out unchanged
        assertNull(outContent);
    }

    @Test
    void addStatus_whenStatusManagerThrowsRuntimeException_shouldPropagate() {
        // GIVEN – context with manager that throws
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        resilientStream.setContext(mockContext);
        doThrow(new RuntimeException("boom")).when(mockStatusManager).add(mockStatusException);
        // WHEN / THEN – the exception bubbles up
        RuntimeException ex = assertThrows(RuntimeException.class, () -> resilientStream.addStatus(mockStatusException));
        assertEquals("boom", ex.getMessage());
        // No System.out output should have been produced
        assertNull(outContent);
    }

    @Test
    void addStatus_multipleValidStatusAdditions_shouldDelegateEachTime() {
        // GIVEN – proper context/manager
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        resilientStream.setContext(mockContext);
        // WHEN – first status
        resilientStream.addStatus(mockStatusA);
        // AND – second status
        resilientStream.addStatus(mockStatusB);
        // THEN – both statuses are added exactly once
        verify(mockContext, times(2)).getStatusManager();
        verify(mockStatusManager, times(1)).add(mockStatusA);
        verify(mockStatusManager, times(1)).add(mockStatusB);
        verifyNoMoreInteractions(mockStatusManager);
    }

    @Test
    void addStatus_contextSetAfterPriorNoContextWarning_shouldNotPrintWarningAgain_andDelegate() throws Exception {
        // 1️⃣ Call with null context – warning printed
        outContent = new ByteArrayOutputStream();
        System.setOut(new PrintStream(outContent));
        resilientStream.addStatus(mockStatus1);
        assertTrue(outContent.toString().contains("LOGBACK: No context given for"));
        assertEquals(1, getNoContextWarning(resilientStream));
        // Reset capture before setting context
        outContent.reset();
        // 2️⃣ Set a valid context
        when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        resilientStream.setContext(mockContext);
        // 3️⃣ Call again – should forward to manager, no warning
        resilientStream.addStatus(mockStatusAfterContext);
        assertEquals("", outContent.toString(), "No warning should be printed after context has been set");
        verify(mockContext, times(1)).getStatusManager();
        verify(mockStatusManager, times(1)).add(mockStatusAfterContext);
    }

    @Test
    void addStatus_whenContextGetStatusManagerThrowsRuntimeException_shouldPropagate() {
        // GIVEN – context that throws on getStatusManager()
        when(mockContext.getStatusManager()).thenThrow(new RuntimeException("ctx boom"));
        resilientStream.setContext(mockContext);
        // WHEN / THEN – exception propagates, no System.out output
        RuntimeException ex = assertThrows(RuntimeException.class, () -> resilientStream.addStatus(mockStatusCtxException));
        assertEquals("ctx boom", ex.getMessage());
        // Verify that manager was never touched
        verifyNoInteractions(mockStatusManager);
        assertNull(outContent);
    }
}
