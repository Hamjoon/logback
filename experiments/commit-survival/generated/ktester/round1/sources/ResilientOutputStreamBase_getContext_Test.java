package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.ContextBase;
import java.io.IOException;
import java.io.OutputStream;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_getContext_Test {

    private TestResilientOutputStream subject;

    @Mock
    private Context mockContext;

    @Mock
    private Context mockContextA;

    @Mock
    private Context mockContextB;

    @Mock
    private RecoveryListener mockRecoveryListener;

    /**
     * Simple concrete implementation used only for testing.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {

        @Override
        String getDescription() {
            return "test";
        }

        @Override
        OutputStream openNewOutputStream() {
            // Return a dummy stream; it will never be used in these tests.
            return new OutputStream() {

                @Override
                public void write(int b) {
                    /* no‑op */
                }
            };
        }
    }

    /**
     * A concrete subclass of {@link ContextBase} used to verify that the exact instance is returned.
     */
    private static class SubclassContext extends ContextBase {
        // No extra behaviour – we only need a distinct runtime type.
    }

    @BeforeEach
    void setupBeforeEach() {
        subject = new TestResilientOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup needed.
        subject = null;
    }

    @Test
    @DisplayName("getContext() returns null when no context has been set")
    void returnsNullWhenNotSet() {
        // Given: a freshly created instance (setup done in @BeforeEach)
        // When
        Context result = subject.getContext();
        // Then
        assertNull(result, "Context should be null before setContext() is called");
    }

    @Test
    @DisplayName("getContext() returns the Context instance that was set")
    void returnsContextThatWasSet() {
        // Given
        subject.setContext(mockContextA);
        // When
        Context result = subject.getContext();
        // Then
        assertSame(mockContextA, result, "getContext() should return the exact Context that was set");
    }

    @Test
    @DisplayName("Context can be replaced by a second setContext call")
    void contextReplacedBySecondCall() {
        // Given
        subject.setContext(mockContextA);
        // replace
        subject.setContext(mockContextB);
        // When
        Context result = subject.getContext();
        // Then
        assertSame(mockContextB, result, "The latest Context (mockContextB) must be returned after replacement");
    }

    @Test
    @DisplayName("setContext(null) clears the stored Context")
    void setContextNullClears() {
        // Given
        subject.setContext(mockContextA);
        // explicit clear
        subject.setContext(null);
        // When
        Context result = subject.getContext();
        // Then
        assertNull(result, "Context should be null after setContext(null)");
    }

    @Test
    @DisplayName("Changing from non‑null to null context works correctly")
    void changeFromNonNullToNull() {
        // Given
        subject.setContext(mockContextA);
        subject.setContext(null);
        // When
        Context result = subject.getContext();
        // Then
        assertNull(result, "After clearing, getContext() must return null");
    }

    @Test
    @DisplayName("Setting a Context after an initial null works")
    void setAfterInitialNull() {
        // Given: start with null (default)
        subject.setContext(mockContextB);
        // When
        Context result = subject.getContext();
        // Then
        assertSame(mockContextB, result, "Context set after an initial null should be returned correctly");
    }

    @Test
    @DisplayName("Setting the same Context instance twice is idempotent")
    void setSameInstanceTwice() {
        // Given
        subject.setContext(mockContextA);
        // same instance again
        subject.setContext(mockContextA);
        // When
        Context result = subject.getContext();
        // Then
        assertSame(mockContextA, result, "Repeated setContext with the same instance should leave the reference unchanged");
    }

    @Test
    @DisplayName("A subclass of Context is returned unchanged")
    void subclassContextReturnedAsIs() {
        // Given
        SubclassContext subclassContext = new SubclassContext();
        subject.setContext(subclassContext);
        // When
        Context result = subject.getContext();
        // Then
        assertSame(subclassContext, result, "The exact subclass instance must be returned without conversion");
        assertTrue(result instanceof SubclassContext, "Returned Context should retain its subclass type");
    }

    @Test
    @DisplayName("Adding a RecoveryListener does not modify the stored Context")
    void addRecoveryListenerDoesNotChangeContext() {
        // Given
        subject.setContext(mockContextA);
        // When
        subject.addRecoveryListener(mockRecoveryListener);
        // Then
        Context result = subject.getContext();
        assertSame(mockContextA, result, "Context must remain unchanged after addRecoveryListener");
    }

    @Test
    @DisplayName("Calling close() does not modify the stored Context")
    void closeDoesNotChangeContext() {
        // Given
        subject.setContext(mockContextA);
        // When
        try {
            subject.close();
        } catch (IOException e) {
            fail("close() threw an unexpected IOException: " + e.getMessage());
        }
        // Then
        Context result = subject.getContext();
        assertSame(mockContextA, result, "Context must remain unchanged after close()");
    }

    @Test
    @DisplayName("Calling flush() does not modify the stored Context")
    void flushDoesNotChangeContext() {
        // Given
        subject.setContext(mockContextA);
        // When
        subject.flush();
        // Then
        Context result = subject.getContext();
        assertSame(mockContextA, result, "Context must remain unchanged after flush()");
    }
}
