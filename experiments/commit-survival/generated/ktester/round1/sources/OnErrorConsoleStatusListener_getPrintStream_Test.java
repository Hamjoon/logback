package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.io.PrintStream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OnErrorConsoleStatusListener_getPrintStream_Test {

    private TestableOnErrorConsoleStatusListener listener;

    /**
     * Simple subclass that makes the protected method publicly accessible.
     */
    private static class TestableOnErrorConsoleStatusListener extends OnErrorConsoleStatusListener {

        public PrintStream getPrintStreamPublic() {
            return super.getPrintStream();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        listener = new TestableOnErrorConsoleStatusListener();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear reference – not strictly required but keeps the pattern consistent.
        listener = null;
    }

    @Test
    void getPrintStream_returnsSystemErr() {
        // Given – the listener instance is already created in @BeforeEach
        // When
        PrintStream result = listener.getPrintStreamPublic();
        // Then
        assertSame(System.err, result, "OnErrorConsoleStatusListener#getPrintStream() should return System.err");
    }
}
