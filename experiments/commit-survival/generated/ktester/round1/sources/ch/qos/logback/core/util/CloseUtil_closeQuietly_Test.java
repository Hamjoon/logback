import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.IOException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CloseUtil_closeQuietly_Test {

    class LocalCountingCloseable implements Closeable {

        int count = 0;

        @Override
        public void close() {
            count++;
        }

        int getCount() {
            return count;
        }
    }

    class LocalCountingExceptionCloseable implements Closeable {

        int count = 0;

        @Override
        public void close() throws IOException {
            count++;
            throw new IOException("forced");
        }

        int getCount() {
            return count;
        }
    }

    /**
     * Simple {@link Closeable} that counts how many times {@code close()} is called.
     */
    class CountingCloseable implements Closeable {

        int count = 0;

        @Override
        public void close() {
            count++;
        }

        int getCount() {
            return count;
        }
    }

    /**
     * {@link Closeable} that counts and then throws an {@link IOException}.
     */
    class CountingExceptionCloseable implements Closeable {

        int count = 0;

        @Override
        public void close() throws IOException {
            count++;
            throw new IOException("forced");
        }

        int getCount() {
            return count;
        }
    }

//     class LocalCountingCloseable implements Closeable {

        int count = 0;

        @Override
        public void close() {
            count++;
        }

        int getCount() {
            return count;
        }
    }

//     class LocalCountingExceptionCloseable implements Closeable {

        int count = 0;

        @Override
        public void close() throws IOException {
            count++;
            throw new IOException("forced");
        }

        int getCount() {
            return count;
        }
    }

    /**
     * Closeable that counts and then throws an {@link IOException}.
     */
//     @Test
//     void closeQuietly_NullCloseable_DoesNothing() {
//         // given
//         Closeable nullCloseable = null;
//         // when / then
//         assertDoesNotThrow(() -> CloseUtil.closeQuietly(nullCloseable));
//     }

//     @Test
//     void closeQuietly_CloseableClosesSuccessfully() throws IOException {
//         // given
//         Closeable mockCloseable = mock(Closeable.class);
//         // when
//         CloseUtil.closeQuietly(mockCloseable);
//         // then
//         verify(mockCloseable, times(1)).close();
//     }

//     @Test
//     void closeQuietly_CloseableThrowsIOException_IsCaughtSilently() throws IOException {
//         // given
//         Closeable mockCloseable = mock(Closeable.class);
//         doThrow(new IOException("simulated IO error")).when(mockCloseable).close();
//         // when / then
//         assertDoesNotThrow(() -> CloseUtil.closeQuietly(mockCloseable));
//         // verify that close() was still invoked despite the exception
//         verify(mockCloseable, times(1)).close();
//     }

//     @Test
//     @DisplayName("Unchecked RuntimeException from close() propagates")
//     void closeQuietly_UncheckedRuntimeException_Propagates() {
//         // given: a Closeable whose close() throws a RuntimeException
//         Closeable badCloseable = new Closeable() {
// 
//             @Override
//             public void close() {
//                 throw new IllegalStateException("runtime failure");
//             }
//         };
//         // when / then: the RuntimeException must bubble up
//         IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> CloseUtil.closeQuietly(badCloseable));
//         assertEquals("runtime failure", thrown.getMessage());
//     }

//     @Test
//     @DisplayName("Error thrown from close() propagates")
//     void closeQuietly_Error_Propagates() {
//         // given: a Closeable whose close() throws an AssertionError
//         Closeable errorCloseable = new Closeable() {
// 
//             @Override
//             public void close() {
//                 throw new AssertionError("forced error");
//             }
//         };
//         // when / then: the AssertionError must bubble up
//         AssertionError thrown = assertThrows(AssertionError.class, () -> CloseUtil.closeQuietly(errorCloseable));
//         assertEquals("forced error", thrown.getMessage());
//     }

//     @Test
//     @DisplayName("Invocation count – successful close")
//     void closeQuietly_InvocationCount_SuccessfulClose() {
//         // given: a Closeable that counts how many times close() is called
//         class LocalCountingCloseable implements Closeable {
// 
//             int count = 0;
// 
//             @Override
//             public void close() {
//                 count++;
//             }
// 
//             int getCount() {
//                 return count;
//             }
//         }
//         LocalCountingCloseable counting = new LocalCountingCloseable();
//         // when
//         CloseUtil.closeQuietly(counting);
//         // then
//         assertEquals(1, counting.getCount(), "close() should be invoked exactly once for a successful close");
//     }

//     @Test
//     @DisplayName("Invocation count – IOException is suppressed but close() called once")
//     void closeQuietly_InvocationCount_IOExceptionSuppressed() {
//         // given: a Closeable that increments a counter and then throws IOException
//         class LocalCountingExceptionCloseable implements Closeable {
// 
//             int count = 0;
// 
//             @Override
//             public void close() throws IOException {
//                 count++;
//                 throw new IOException("forced");
//             }
// 
//             int getCount() {
//                 return count;
//             }
//         }
//         LocalCountingExceptionCloseable counting = new LocalCountingExceptionCloseable();
//         // when / then: method must not throw and count must be 1
//         assertDoesNotThrow(() -> CloseUtil.closeQuietly(counting));
//         assertEquals(1, counting.getCount(), "close() should be invoked exactly once even when IOException is thrown");
//     }

//     @Test
//     @DisplayName("Standard Closeable subclass – ByteArrayInputStream")
//     void closeQuietly_ByteArrayInputStream_NoException() throws IOException {
//         // given: a ByteArrayInputStream (its close() is a no‑op)
//         ByteArrayInputStream bais = new ByteArrayInputStream(new byte[0]);
//         // when / then: should not throw
//         assertDoesNotThrow(() -> CloseUtil.closeQuietly(bais));
//     }

//     @Test
//     @DisplayName("Standard Closeable subclass – ByteArrayOutputStream that throws IOException")
//     void closeQuietly_ByteArrayOutputStream_IOExceptionSuppressed() {
//         // given: an anonymous ByteArrayOutputStream that overrides close() to throw IOException
//         ByteArrayOutputStream baos = new ByteArrayOutputStream() {
// 
//             @Override
//             public void close() throws IOException {
//                 throw new IOException("forced");
//             }
//         };
//         // when / then: IOException must be swallowed
//         assertDoesNotThrow(() -> CloseUtil.closeQuietly(baos));
//     }

    /* --------------------------------------------------------------------- */
//     @Test
//     @DisplayName("Calling closeQuietly(Closeable) does not accidentally invoke overloads")
//     void closeQuietly_DoesNotCallOtherOverloads() {
//         // The class also declares overloads for ServerSocket and Socket,
//         // but they are not implemented here. This test simply ensures the
//         // Closeable overload works in isolation.
//         Closeable mockCloseable = mock(Closeable.class);
//         assertDoesNotThrow(() -> CloseUtil.closeQuietly(mockCloseable));
//         verify(mockCloseable, times(1)).close();
//     }
}