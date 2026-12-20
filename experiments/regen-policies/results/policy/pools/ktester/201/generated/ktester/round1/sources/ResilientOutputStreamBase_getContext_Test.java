package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import java.io.OutputStream;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_getContext_Test {

    private TestResilientOutputStream resilientOutputStream;

    @Mock
    private Context mockContext;

    /**
     * Simple concrete implementation of the abstract {@link ResilientOutputStreamBase}
     * that provides no‑op implementations for the abstract methods. This allows us
     * to instantiate the class under test without pulling in any heavy dependencies.
     */
    private static class TestResilientOutputStream extends ResilientOutputStreamBase {

        @Override
        String getDescription() {
            return "test";
        }

        @Override
        OutputStream openNewOutputStream() {
            // Returning a dummy OutputStream; it will never be used in the getContext tests.
            return new OutputStream() {

                @Override
                public void write(int b) {
                    // no‑op
                }
            };
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        resilientOutputStream = new TestResilientOutputStream();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the instance is cleared after each test to avoid side effects.
        resilientOutputStream = null;
    }

    @Test
    @DisplayName("getContext() returns null when no context has been set")
    void getContext_returnsNullWhenNotSet() {
        // Given: a freshly created ResilientOutputStreamBase (no context set)
        // When
        Context result = resilientOutputStream.getContext();
        // Then
        assertNull(result, "Context should be null before it is set");
    }

    @Test
    @DisplayName("getContext() returns the same Context instance that was set via setContext")
    void getContext_returnsContextSetBySetter() {
        // Given
        resilientOutputStream.setContext(mockContext);
        // When
        Context result = resilientOutputStream.getContext();
        // Then
        assertNotNull(result, "Context should not be null after being set");
        assertSame(mockContext, result, "getContext() should return the exact instance passed to setContext()");
    }

    @Test
    @DisplayName("getContext() returns null after setContext(null) is called")
    void getContext_returnsNullAfterExplicitNullSet() {
        // Given: a context was previously set (to ensure the nulling logic works)
        resilientOutputStream.setContext(mockContext);
        assertNotNull(resilientOutputStream.getContext(), "Pre‑condition: context should be non‑null after initial set");
        // When: we explicitly clear the context
        resilientOutputStream.setContext(null);
        Context result = resilientOutputStream.getContext();
        // Then: getContext should return null
        assertNull(result, "Context should be null after setContext(null) is invoked");
    }
}