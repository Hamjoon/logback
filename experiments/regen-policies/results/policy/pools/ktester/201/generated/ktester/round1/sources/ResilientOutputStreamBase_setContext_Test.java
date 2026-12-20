package ch.qos.logback.core.recovery;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class ResilientOutputStreamBase_setContext_Test {

    /**
     * Instance under test.
     */
    private TestResilientOutputStreamBase resilient;

    /**
     * Mocked Context that will be passed to {@code setContext}.
     */
    @Mock
    private Context mockContext;

    /**
     * Concrete implementation of the abstract class for testing purposes.
     */
    private static class TestResilientOutputStreamBase extends ResilientOutputStreamBase {

        @Override
        String getDescription() {
            return "test-resilient-output-stream";
        }

        @Override
        OutputStream openNewOutputStream() {
            // A simple in‑memory stream – the actual content is irrelevant for the setContext test.
            return new ByteArrayOutputStream();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Ensure a clean instance for every test to avoid state leakage.
        resilient = new TestResilientOutputStreamBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release references – helps the garbage collector in long test suites.
        resilient = null;
    }

    /**
     * Supplies argument triples for the parameterized test above.
     */
    private static Stream<Arguments> provideContextsForMultipleInvocations() {
        Context ctxA = mock(Context.class);
        Context ctxB = mock(Context.class);
        return Stream.of(// non‑null followed by another non‑null
        arguments(ctxA, ctxB, ctxB), // non‑null followed by null
        arguments(ctxA, null, null), // null followed by non‑null
        arguments(null, ctxB, ctxB));
    }

    @Test
    @DisplayName("setContext stores the provided Context and getContext returns it")
    void setContext_storesProvidedContext() {
        // GIVEN – a mocked Context (already injected by Mockito)
        // WHEN
        resilient.setContext(mockContext);
        // THEN
        assertSame(mockContext, resilient.getContext(), "The context returned by getContext() should be the same instance passed to setContext()");
    }

    @Test
    @DisplayName("setContext accepts null and getContext returns null")
    void setContext_acceptsNull() {
        // GIVEN – a previously set (non‑null) context
        resilient.setContext(mockContext);
        assertNotNull(resilient.getContext(), "Pre‑condition: context should be non‑null before setting null");
        // WHEN
        resilient.setContext(null);
        // THEN
        assertNull(resilient.getContext(), "After setting a null context, getContext() should return null");
    }

    @Test
    @DisplayName("setContext can be called multiple times with different Contexts")
    void setContext_multipleInvocationsReplacePreviousContext() {
        // GIVEN
        Context firstContext = mock(Context.class);
        Context secondContext = mock(Context.class);
        // WHEN – first assignment
        resilient.setContext(firstContext);
        // THEN
        assertSame(firstContext, resilient.getContext());
        // WHEN – second assignment
        resilient.setContext(secondContext);
        // THEN
        assertSame(secondContext, resilient.getContext(), "The most recent Context should replace the previous one");
    }
}