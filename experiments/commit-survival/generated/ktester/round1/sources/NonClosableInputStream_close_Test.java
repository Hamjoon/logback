package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.io.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
// suppress “unnecessary stubbing” failures
@MockitoSettings(strictness = Strictness.LENIENT)
class NonClosableInputStream_close_Test {

    /**
     * Mocked delegate stream that will be wrapped by {@link NonClosableInputStream}.
     */
    @Mock
    InputStream delegate;

    /**
     * Instance under test.
     */
    NonClosableInputStream nonClosable;

    /* --------------------------------------------------------------
     *  Helper class for close‑count tracking
     * -------------------------------------------------------------- */
    private static class CountingInputStream extends InputStream {

        private int closeCount = 0;

        @Override
        public int read() throws IOException {
            // end‑of‑stream – not relevant for these tests
            return -1;
        }

        @Override
        public void close() throws IOException {
            closeCount++;
            super.close();
        }

        int getCloseCount() {
            return closeCount;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the mocked delegate.
        nonClosable = new NonClosableInputStream(delegate);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the mock to avoid interference between tests.
        clearInvocations(delegate);
        nonClosable = null;
    }

    @Test
    void closeDoesNotCloseUnderlyingStream() throws IOException {
        // GIVEN: a NonClosableInputStream wrapping a mocked InputStream (already set up in @BeforeEach)
        // WHEN: the overridden close() is called
        nonClosable.close();
        // THEN: the underlying InputStream must NOT have been closed.
        verify(delegate, never()).close();
        // Additionally, ensure that other operations are still delegated correctly.
        when(delegate.read()).thenReturn(42);
        int readByte = nonClosable.read();
        assertEquals(42, readByte, "read() should be delegated to the underlying stream");
        verify(delegate, times(1)).read();
    }

    @Test
    void realCloseClosesUnderlyingStream() throws IOException {
        // GIVEN: a NonClosableInputStream wrapping a mocked InputStream
        // WHEN: realClose() is invoked
        nonClosable.realClose();
        // THEN: the underlying InputStream must be closed exactly once.
        verify(delegate, times(1)).close();
    }

    @Test
    void closeIsIdempotent_multipleCallsDoNotCloseDelegate() throws IOException {
        // GIVEN: a fresh NonClosableInputStream (setup in @BeforeEach)
        // WHEN: close() is called several times
        nonClosable.close();
        nonClosable.close();
        nonClosable.close();
        // THEN: delegate.close() is never invoked
        verify(delegate, never()).close();
    }

    @Test
    void closeSwallowsExceptionFromUnderlyingClose() throws IOException {
        // GIVEN: delegate.close() throws an IOException
        doThrow(new IOException("underlying close failure")).when(delegate).close();
        // WHEN / THEN: invoking NonClosableInputStream.close() must NOT propagate the exception
        assertDoesNotThrow(() -> nonClosable.close(), "NonClosableInputStream.close() should suppress any IOException from the delegate");
        // No verification of delegate.close() is needed – the contract is that close() is ignored.
    }

    @Test
    void readAfterCloseWorksOnRealStream() throws IOException {
        // GIVEN: a real ByteArrayInputStream with known data
        byte[] data = "logback".getBytes();
        ByteArrayInputStream real = new ByteArrayInputStream(data);
        NonClosableInputStream stream = new NonClosableInputStream(real);
        // WHEN: close() is called (no‑op) and then read()
        stream.close();
        int firstByte = stream.read();
        // THEN: the first byte matches the underlying data and no exception is thrown
        assertEquals(data[0] & 0xFF, firstByte, "read() after close() should return the first byte of the underlying stream");
    }

    @Test
    void availableUnchangedAfterClose() throws IOException {
        // GIVEN: a ByteArrayInputStream with 10 bytes
        byte[] data = new byte[10];
        ByteArrayInputStream real = new ByteArrayInputStream(data);
        NonClosableInputStream stream = new NonClosableInputStream(real);
        int before = stream.available();
        // WHEN: close() is invoked
        stream.close();
        int after = stream.available();
        // THEN: available() returns the same value
        assertEquals(before, after, "available() should be unchanged after calling close()");
    }

    @Test
    void skipWorksAfterClose() throws IOException {
        // GIVEN: a stream containing 20 bytes (value does not matter)
        byte[] data = new byte[20];
        ByteArrayInputStream real = new ByteArrayInputStream(data);
        NonClosableInputStream stream = new NonClosableInputStream(real);
        // WHEN: close() then skip(5)
        stream.close();
        long skipped = stream.skip(5L);
        // THEN: exactly 5 bytes are skipped
        assertEquals(5L, skipped, "skip() after close() should skip the requested number of bytes");
    }

    @Test
    void markResetWorksAfterClose() throws IOException {
        // GIVEN: a stream with known content
        byte[] data = "abcdef".getBytes();
        ByteArrayInputStream real = new ByteArrayInputStream(data);
        NonClosableInputStream stream = new NonClosableInputStream(real);
        // Mark at position 0, read a byte, then close and reset
        stream.mark(data.length);
        // should be 'a'
        int firstRead = stream.read();
        // no‑op
        stream.close();
        // should go back to mark
        stream.reset();
        // should be 'a' again
        int afterReset = stream.read();
        // THEN: the byte after reset matches the first read byte
        assertEquals(firstRead, afterReset, "reset() after close() should return the stream to the previously marked position");
    }

    @Test
    void closeAfterRealCloseDoesNotReinvokeDelegateClose() throws IOException {
        // GIVEN: a custom InputStream that counts close invocations
        CountingInputStream counting = new CountingInputStream();
        NonClosableInputStream stream = new NonClosableInputStream(counting);
        // WHEN: realClose() is called (should close underlying once)
        stream.realClose();
        assertEquals(1, counting.getCloseCount(), "realClose() must close the underlying stream exactly once");
        // AND: subsequent close() must NOT call delegate.close() again
        stream.close();
        assertEquals(1, counting.getCloseCount(), "close() after realClose() must not invoke delegate.close() again");
    }

    @Test
    void multipleCloseCallsNeverInvokeDelegateClose() throws IOException {
        // GIVEN: a mock that increments a counter when close() is called
        InputStream countingMock = mock(InputStream.class);
        // The stubbing is kept (it will be ignored thanks to LENIENT strictness)
        doAnswer(invocation -> {
            // No side‑effect needed; just count via Mockito verification later
            return null;
        }).when(countingMock).close();
        NonClosableInputStream stream = new NonClosableInputStream(countingMock);
        // WHEN: close() is called three times
        stream.close();
        stream.close();
        stream.close();
        // THEN: delegate.close() was never invoked
        verify(countingMock, never()).close();
    }
}
