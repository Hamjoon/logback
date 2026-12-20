package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.PrintStream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OnErrorConsoleStatusListener_getPrintStream_Test {

    private OnErrorConsoleStatusListener listener;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        listener = new OnErrorConsoleStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // No per‑test cleanup required.
        listener = null;
    }

    @Test
    void getPrintStream_returnsSystemErr() {
        // Given – the listener instance is already created in @BeforeEach
        // When
        PrintStream result = listener.getPrintStream();
        // Then
        assertSame(System.err, result, "OnErrorConsoleStatusListener#getPrintStream() should return System.err");
    }
}
