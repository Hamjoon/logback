package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import java.io.IOException;
import java.io.InputStream;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class NonClosableInputStream_close_Test {

    /**
     * Mocked delegate stream used for verification.
     */
    @Mock
    private InputStream delegate;

    /**
     * Instance under test.
     */
    private NonClosableInputStream nonClosableInputStream;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks (MockitoExtension already does this, but explicit call
        // makes the intention clear if the extension is removed later).
        MockitoAnnotations.openMocks(this);
        // Create the object under test with the mocked delegate.
        nonClosableInputStream = new NonClosableInputStream(delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Verify that no unexpected interactions have occurred.
        // This is optional but helps catch accidental calls.
        verifyNoMoreInteractions(delegate);
    }

    /**
     * Supplies the scenarios for {@link #closeDoesNotCloseUnderlyingStream_behaviour(String, int)}.
     *
     * @return a stream of arguments: operation name and the expected integer result.
     */
    private static Stream<Arguments> provideCloseDoesNotCloseScenarios() {
        return Stream.of(// read() should return the first byte ('A' == 65)
        Arguments.of("read", (int) 'A'), // available() should report the full length (3 bytes)
        Arguments.of("available", 3));
    }

    @Test
    @DisplayName("close() should NOT close the underlying InputStream")
    void closeDoesNotCloseUnderlyingStream() throws IOException {
        // GIVEN: a NonClosableInputStream wrapping a mocked InputStream (already set up).
        // WHEN: the close() method is invoked.
        nonClosableInputStream.close();
        // THEN: the underlying InputStream's close() must never be called.
        verify(delegate, never()).close();
    }

    @Test
    @DisplayName("realClose() should close the underlying InputStream")
    void realCloseClosesUnderlyingStream() throws IOException {
        // GIVEN: a NonClosableInputStream wrapping a mocked InputStream.
        // WHEN: realClose() is called.
        nonClosableInputStream.realClose();
        // THEN: the underlying InputStream's close() must be invoked exactly once.
        verify(delegate, times(1)).close();
    }

    /**
     * Verifies that after invoking {@code close()} the wrapper remains fully
     * functional: reading returns the first byte and {@code available()}
     * reports the correct number of remaining bytes.
     *
     * @param operation the operation to perform after close (\"read\" or \"available\")
     * @param expected  the expected result of the operation
     */
    @ParameterizedTest(name = "[{index}] operation={0}, expected={1}")
    @MethodSource("provideCloseDoesNotCloseScenarios")
    @DisplayName("close() must leave the underlying stream usable")
    void closeDoesNotCloseUnderlyingStream_behaviour(String operation, int expected) throws IOException {
        // GIVEN: a real ByteArrayInputStream containing the bytes of \"ABC\".
        byte[] data = "ABC".getBytes(StandardCharsets.UTF_8);
        InputStream realDelegate = new ByteArrayInputStream(data);
        NonClosableInputStream stream = new NonClosableInputStream(realDelegate);
        // WHEN: the wrapper's close() is called (no‑op).
        stream.close();
        // AND: the requested operation is performed.
        int actual;
        if ("read".equals(operation)) {
            // should return the byte for 'A' (65)
            actual = stream.read();
        } else if ("available".equals(operation)) {
            // should report 3 remaining bytes
            actual = stream.available();
        } else {
            fail("Unsupported operation: " + operation);
            // unreachable, but keeps the compiler happy
            return;
        }
        // THEN: the result matches the expectation, proving the stream is still open.
        assertEquals(expected, actual, () -> "After close(), operation '" + operation + "' returned unexpected value.");
    }
}