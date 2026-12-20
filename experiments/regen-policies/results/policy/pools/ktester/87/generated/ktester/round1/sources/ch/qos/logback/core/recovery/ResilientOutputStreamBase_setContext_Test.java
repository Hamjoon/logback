package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.*;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_setContext_Test {

    private TestResilientOutputStreamBase resilientStream;

    @Mock
    private Context // Mockito will provide a mock Context instance
    mockContext;

    /**
     * Concrete implementation used only for testing the abstract base class.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        String getDescription() {
            return "TestResilientOutputStreamBase";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // Return a simple in‑memory stream – the actual content is irrelevant for the setContext test.
            return new ByteArrayOutputStream();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test so that state does not leak between tests.
        resilientStream = new TestResilientOutputStreamBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the stream is closed after each test to release any underlying resources.
        try {
            resilientStream.close();
        } catch (IOException ignored) {
            // Ignored – closing a ByteArrayOutputStream never throws, but we guard against future changes.
        }
    }

    @Test
    void setContext_assignsContext_correctly() {
        // GIVEN – a fresh ResilientOutputStreamBase instance and a mock Context (provided by Mockito)
        // WHEN – the context is set
        resilientStream.setContext(mockContext);
        // THEN – the internal context should be the same instance that was supplied
        assertSame(mockContext, resilientStream.getContext(), "The context returned by getContext() must be the same instance passed to setContext()");
    }

    @Test
    void setContext_canBeReassigned() {
        // GIVEN
        // first mock supplied by the field
        Context firstContext = mockContext;
        // a second distinct mock
        Context secondContext = org.mockito.Mockito.mock(Context.class);
        // WHEN
        resilientStream.setContext(firstContext);
        assertSame(firstContext, resilientStream.getContext(), "Initial context should be stored correctly");
        resilientStream.setContext(secondContext);
        // THEN
        assertSame(secondContext, resilientStream.getContext(), "A subsequent call to setContext should replace the previous context");
    }

    @Test
    void setContext_withNull_clearsStoredContext() {
        // GIVEN – set a non‑null context first to ensure there is something to clear
        resilientStream.setContext(mockContext);
        assertNotNull(resilientStream.getContext(), "Pre‑condition: context should be non‑null before clearing");
        // WHEN – setContext is called with null
        resilientStream.setContext(null);
        // THEN – getContext must return null
        assertNull(resilientStream.getContext(), "Passing null to setContext should clear the stored context and getContext() must return null");
    }

    @Test
    void setContext_doesNotAlterOtherState() {
        // Capture the initial state of the fields that must stay unchanged.
        boolean initialPresumedClean = resilientStream.presumedClean;
        OutputStream initialOs = resilientStream.os;
        List<RecoveryListener> initialListeners = resilientStream.recoveryListeners;
        // Sanity checks for the initial state (these are the defaults defined in the base class)
        assertTrue(initialPresumedClean, "presumedClean should start as true");
        assertNull(initialOs, "os should start as null");
        assertNotNull(initialListeners, "recoveryListeners list should be initialised (non‑null)");
        int initialListenerCount = initialListeners.size();
        // WHEN – set a (mock) context
        resilientStream.setContext(mockContext);
        // THEN – verify that the other fields are untouched
        assertEquals(initialPresumedClean, resilientStream.presumedClean, "setContext must not modify presumedClean");
        assertSame(initialOs, resilientStream.os, "setContext must not modify the underlying OutputStream (os)");
        assertSame(initialListeners, resilientStream.recoveryListeners, "setContext must not replace the recoveryListeners collection");
        assertEquals(initialListenerCount, resilientStream.recoveryListeners.size(), "setContext must not add or remove listeners");
    }
}
