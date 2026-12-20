package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.io.PrintStream;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class XTeeOutputStream_isClosed_Test {

    @Mock
    PrintStream // dependency for the constructor
    mockPrintStream;

    // system under test
    XTeeOutputStream xteeOutputStream;

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate the class under test with the mocked PrintStream.
        // The real constructor of XTeeOutputStream expects a PrintStream.
        xteeOutputStream = new XTeeOutputStream(mockPrintStream);
    }

    @AfterEach
    void teardownAfterEach() throws IOException {
        // Ensure the stream is closed after each test to avoid resource leaks.
        // The close() method may have been stubbed to throw – we ignore it here.
        if (!xteeOutputStream.isClosed()) {
            try {
                xteeOutputStream.close();
            } catch (IOException ignored) {
                // Ignored – the purpose of this block is only cleanup.
            }
        }
    }

    @Test
    void isClosed_ShouldReturnFalse_ByDefault() {
        // given – the stream has just been created (handled in @BeforeEach)
        // when
        boolean result = xteeOutputStream.isClosed();
        // then
        assertFalse(result, "A newly created XTeeOutputStream should not be marked as closed");
    }

    @Test
    void isClosed_ShouldReturnTrue_AfterClose() throws IOException {
        // given – the stream is open (created in @BeforeEach)
        // when
        // close the stream
        xteeOutputStream.close();
        boolean result = xteeOutputStream.isClosed();
        // then
        assertTrue(result, "After calling close(), XTeeOutputStream should report it is closed");
    }

    @Test
    void isClosed_ShouldRemainTrue_WhenCloseCalledMultipleTimes() throws IOException {
        // description: Calling close() twice should leave the closed flag true;
        // the second call must not revert the flag, so isClosed() remains true.
        // first close – normal behaviour
        xteeOutputStream.close();
        // second close – should be idempotent and not throw (or re‑throw) any
        // unexpected exception. If the underlying PrintStream throws, we let it
        // propagate because the contract of XTeeOutputStream is not to reset
        // the flag.
        xteeOutputStream.close();
        // verify flag
        assertTrue(xteeOutputStream.isClosed(), "After two successive close() calls the stream must still be reported as closed");
    }

    @Test
    void isClosed_ShouldRemainFalse_AfterWrite() throws IOException {
        // description: Writing data to the stream without closing it must not affect
        // the closed flag; isClosed() should still return false.
        // arrange – some dummy data
        byte[] data = "test".getBytes();
        // act – write to the stream (the method exists in the superclass TeeOutputStream)
        xteeOutputStream.write(data);
        // assert – closed flag unchanged
        assertFalse(xteeOutputStream.isClosed(), "Writing to the stream must not set the closed flag");
    }

    @Test
    void isClosed_ShouldBeTrue_EvenIfCloseThrowsIOException() throws IOException {
        // description: If close() throws an IOException, the implementation is expected
        // to still mark the stream as closed; isClosed() returns true.
        // arrange – make the mocked PrintStream throw when close() is invoked
        doThrow(new IOException("simulated failure")).when(mockPrintStream).close();
        // act – invoke close() on the XTeeOutputStream and swallow the exception
        try {
            xteeOutputStream.close();
            fail("Expected IOException to be thrown from close()");
        } catch (IOException ignored) {
            // Expected – we only care about the side‑effect on the closed flag
        }
        // assert – the closed flag must be true despite the exception
        assertTrue(xteeOutputStream.isClosed(), "Even when close() throws, XTeeOutputStream should report itself as closed");
    }
}
