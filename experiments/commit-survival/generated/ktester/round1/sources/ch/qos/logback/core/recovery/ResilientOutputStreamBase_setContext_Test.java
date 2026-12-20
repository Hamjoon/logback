package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import java.io.IOException;
import java.io.OutputStream;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_setContext_Test {

    private TestResilientOutputStreamBase resilientStream;

    @Mock
    private Context // Mockito will provide a mock instance
    mockContext;

    /**
     * Concrete implementation used only for testing the non‑abstract behaviour.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        String getDescription() {
            return "test description";
        }

        @Override
        OutputStream openNewOutputStream() throws IOException {
            // Return a dummy stream – it will never be used in the setContext tests.
            return new OutputStream() {

                @Override
                public void write(int b) throws IOException {
                    // no‑op
                }
            };
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        resilientStream = new TestResilientOutputStreamBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – helps the garbage collector and makes
        // sure no test accidentally re‑uses a stale instance.
        resilientStream = null;
    }

    @Test
    void setContext_assignsContextCorrectly() {
        // GIVEN – a fresh ResilientOutputStreamBase and a mocked Context (already prepared by Mockito)
        // WHEN – the context is set
        resilientStream.setContext(mockContext);
        // THEN – the internal field should hold the same reference
        assertSame(mockContext, resilientStream.getContext(), "ResilientOutputStreamBase should return the Context that was set via setContext()");
    }

    @Test
    void setContext_canBeCalledMultipleTimes() {
        // GIVEN
        Context firstContext = mockContext;
        Context secondContext = org.mockito.Mockito.mock(Context.class);
        // WHEN
        resilientStream.setContext(firstContext);
        assertSame(firstContext, resilientStream.getContext(), "First call to setContext should store the first Context");
        resilientStream.setContext(secondContext);
        // THEN
        assertSame(secondContext, resilientStream.getContext(), "Second call to setContext should replace the previous Context");
    }

    @Test
    void setContext_doesNotAlterOtherState() {
        // GIVEN – capture the current values of fields that must stay untouched
        boolean presumedCleanBefore = resilientStream.presumedClean;
        int listenersCountBefore = resilientStream.recoveryListeners.size();
        // WHEN – set a (non‑null) context
        resilientStream.setContext(mockContext);
        // THEN – only the context field changes; everything else remains identical
        assertEquals(presumedCleanBefore, resilientStream.presumedClean, "setContext must not modify the presumedClean flag");
        assertEquals(listenersCountBefore, resilientStream.recoveryListeners.size(), "setContext must not add or remove recovery listeners");
    }

    @Test
    @DisplayName("setContext accepts null without side‑effects")
    void setContext_acceptsNull() {
        // GIVEN – a non‑null context previously stored (to ensure we really replace it)
        resilientStream.setContext(mockContext);
        assertNotNull(resilientStream.getContext(), "pre‑condition: context should be non‑null before setting null");
        // WHEN – we set a null context
        resilientStream.setContext(null);
        // THEN – the getter must now return null
        assertNull(resilientStream.getContext(), "After calling setContext(null) the internal context reference should be cleared");
    }

    @Test
    @DisplayName("setContext can be called multiple times; the last call wins")
    void setContext_multipleCalls_lastOneWins() {
        // GIVEN – two distinct mock Context instances
        // supplied by @Mock
        Context firstContext = mockContext;
        // a second mock
        Context secondContext = mock(Context.class);
        // WHEN – first call
        resilientStream.setContext(firstContext);
        assertSame(firstContext, resilientStream.getContext(), "First call to setContext should store the first Context");
        // AND – second call
        resilientStream.setContext(secondContext);
        // THEN – the getter reflects the second Context
        assertSame(secondContext, resilientStream.getContext(), "Second call to setContext should overwrite the previous Context");
    }
}