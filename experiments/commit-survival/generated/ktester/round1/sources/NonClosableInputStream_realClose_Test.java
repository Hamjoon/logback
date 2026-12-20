package ch.qos.logback.core.encoder;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.io.*;
import java.lang.reflect.Constructor;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NonClosableInputStream_realClose_Test {

    @Mock
    private InputStream // underlying stream to be mocked
    mockInputStream;

    private NonClosableInputStream nonClosableInputStream;

    @BeforeEach
    void setupBeforeEach() {
        // Create the instance under test with the mocked InputStream.
        nonClosableInputStream = new NonClosableInputStream(mockInputStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions with the mock to keep each test isolated.
        reset(mockInputStream);
    }

    @Test
    void realCloseShouldDelegateToSuperClose() throws IOException {
        // given – the mock is already prepared by MockitoExtension
        // when
        nonClosableInputStream.realClose();
        // then
        // Verify that the underlying InputStream's close method was invoked exactly once.
        verify(mockInputStream, times(1)).close();
    }

    /**
     * Wrap a real {@link ByteArrayInputStream}, close it via {@code realClose()},
     * then attempt to read – the read must fail with {@link IOException}
     * because the underlying stream has been closed.
     */
    @Test
    void testRealCloseClosesUnderlying() throws IOException {
        // given – a real, non‑mocked underlying stream
        byte[] data = "test".getBytes();
        ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(data);
        NonClosableInputStream nis = new NonClosableInputStream(byteArrayInputStream);
        // when – close the wrapper
        nis.realClose();
        // then – any subsequent read should throw IOException
        assertThrows(IOException.class, nis::read, "Reading after realClose() should throw IOException");
    }

    /**
     * The underlying {@link InputStream}'s {@code close()} throws an {@link IOException}.
     * The wrapper's {@code realClose()} must propagate that exception.
     */
    @Test
    void testRealClosePropagatesIOExceptionFromUnderlying() {
        // given – a custom InputStream that always throws on close()
        InputStream throwingStream = new InputStream() {

            @Override
            public int read() throws IOException {
                return -1;
            }

            @Override
            public void close() throws IOException {
                throw new IOException("forced");
            }
        };
        NonClosableInputStream nis = new NonClosableInputStream(throwingStream);
        // when / then – realClose should throw the same IOException
        IOException ex = assertThrows(IOException.class, nis::realClose, "realClose() should propagate IOException from underlying close()");
        assertEquals("forced", ex.getMessage());
    }

    /**
     * Instantiating {@code NonClosableInputStream} with a {@code null} underlying stream
     * and invoking {@code realClose()} leads to a {@link NullPointerException}
     * because {@code FilterInputStream.close()} dereferences the null field.
     */
    @Test
    void testRealCloseThrowsNullPointerExceptionWhenUnderlyingIsNull() throws Exception {
        // given – use reflection to invoke the protected constructor with null
        Constructor<NonClosableInputStream> ctor = NonClosableInputStream.class.getDeclaredConstructor(InputStream.class);
        ctor.setAccessible(true);
        NonClosableInputStream nis = ctor.newInstance((InputStream) null);
        // when / then – calling realClose should throw NPE
        assertThrows(NullPointerException.class, nis::realClose, "realClose() on a wrapper with null underlying should throw NullPointerException");
    }

    /**
     * Underlying stream throws an {@link IOException} only on the second invocation of {@code close()}.
     * The first {@code realClose()} succeeds; the second must throw the expected IOException.
     */
    @Test
    void testRealCloseThrowsIOExceptionOnSecondCloseIfUnderlyingThrowsOnRepeatedClose() throws IOException {
        // given – a stream that fails on the second close()
        InputStream flakyCloseStream = new InputStream() {

            private int closeCount = 0;

            @Override
            public int read() throws IOException {
                return -1;
            }

            @Override
            public void close() throws IOException {
                closeCount++;
                if (closeCount == 2) {
                    throw new IOException("second close failure");
                }
            }
        };
        NonClosableInputStream nis = new NonClosableInputStream(flakyCloseStream);
        // first close should succeed
        // no exception expected
        nis.realClose();
        // second close should throw IOException
        IOException ex = assertThrows(IOException.class, nis::realClose, "Second realClose() should throw IOException from underlying stream");
        assertEquals("second close failure", ex.getMessage());
    }
}
