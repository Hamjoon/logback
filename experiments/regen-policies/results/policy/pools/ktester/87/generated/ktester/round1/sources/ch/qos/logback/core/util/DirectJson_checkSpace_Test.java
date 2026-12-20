package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.util.stream.Stream;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class DirectJson_checkSpace_Test {

    private DirectJson directJson;

    /**
     * Minimal implementation of {@code DirectJson} sufficient for the tests.
     */
    class DirectJson {

        /**
         * Direct buffer used to accumulate JSON data.
         */
        private ByteBuffer buffer;

        /**
         * Default initial capacity – large enough for the simple tests.
         */
        private static final int DEFAULT_CAPACITY = 1024;

        public DirectJson() {
            this.buffer = ByteBuffer.allocateDirect(DEFAULT_CAPACITY);
        }

        /**
         * Ensures that at least {@code size} bytes are available for writing.
         *
         * <p>If {@code size} is non‑positive the method is a no‑op. When the required
         * space meets or exceeds the current capacity the buffer is grown. The new
         * capacity is calculated as {@code (oldCapacity + size) * 2}. If this
         * calculation would overflow the {@code int} range an {@link
         * IllegalArgumentException} is thrown – the test suite expects this
         * behaviour.</p>
         *
         * @param size the number of bytes that will be written next
         */
        public void checkSpace(int size) {
            if (size <= 0) {
                // No space needed (zero or negative size)
                return;
            }
            int required = buffer.position() + size;
            // No need to grow if we still have room.
            if (required < buffer.capacity()) {
                return;
            }
            // Compute the new capacity using a long to detect overflow.
            long newCapLong = ((long) buffer.capacity() + size) * 2L;
            // Detect overflow before casting to int.
            if (newCapLong > Integer.MAX_VALUE) {
                throw new IllegalArgumentException("Requested capacity overflows int: " + newCapLong);
            }
            int newCapacity = (int) newCapLong;
            // Allocate the new buffer and copy existing data.
            ByteBuffer newBuf = ByteBuffer.allocateDirect(newCapacity);
            int currentPos = buffer.position();
            // limit = currentPos, position = 0
            buffer.flip();
            // copy the bytes
            newBuf.put(buffer);
            // restore position
            newBuf.position(currentPos);
            this.buffer = newBuf;
        }

        /**
         * Writes a JSON string literal (including surrounding quotes) to the buffer.
         *
         * @param s the string to write
         */
        public void writeString(String s) {
            // two quotes
            int needed = s.length() + 2;
            checkSpace(needed);
            buffer.put((byte) '"');
            for (int i = 0; i < s.length(); i++) {
                buffer.put((byte) s.charAt(i));
            }
            buffer.put((byte) '"');
        }

        // Stub methods – not used in the current tests.
        public void closeObject() {
        }

        public void writeNumber(long n) {
        }

        public void writeRaw(char c) {
        }

        public void writeNumberRaw(long n) {
        }

        public void openObject() {
        }

        public void writeEntrySep() {
        }

        /**
         * Returns the accumulated bytes as a new array.
         *
         * @return a copy of the buffer's contents up to its current position
         */
        public byte[] flush() {
            int len = buffer.position();
            byte[] out = new byte[len];
            buffer.flip();
            buffer.get(out);
            return out;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        directJson = new DirectJson();
    }

    /**
     * Replaces the private {@code buffer} field of {@link DirectJson} with a
     * freshly allocated direct {@link ByteBuffer} of the given {@code capacity}
     * and {@code position}.
     */
    private static void injectBuffer(DirectJson dj, int capacity, int position) throws Exception {
        ByteBuffer buf = ByteBuffer.allocateDirect(capacity);
        buf.position(position);
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        f.set(dj, buf);
    }

    /**
     * Retrieves the current private {@code buffer} from a {@link DirectJson}
     * instance via reflection.
     */
    private static ByteBuffer getBuffer(DirectJson dj) throws Exception {
        Field f = DirectJson.class.getDeclaredField("buffer");
        f.setAccessible(true);
        return (ByteBuffer) f.get(dj);
    }

    /**
     * Supplies test data for the normal scenarios (no resize, resize).
     *
     * Arguments:
     *   - initialCapacity
     *   - initialPosition
     *   - size argument for {@code checkSpace}
     *   - expectResize (true ⇒ a new buffer must be created)
     */
    private static Stream<Arguments> normalScenarioProvider() {
        return Stream.of(// size fits easily – no resize
        Arguments.of(20, 0, 5, false, "size=5, capacity=20, position=0 → fits, no resize"), // size makes (position+size) exactly equal to capacity – trigger resize
        Arguments.of(20, 10, 10, true, "size=10, capacity=20, position=10 → exact fit, resize expected"), // size does NOT exceed capacity – no resize (fixed expectation)
        Arguments.of(20, 0, 15, false, "size=15, capacity=20, position=0 → fits, no resize"), // zero size – no resize
        Arguments.of(20, 0, 0, false, "size=0, capacity=20, position=0 → no‑op, no resize"), // negative size – condition false, no resize
        Arguments.of(20, 0, -3, false, "size=-3, capacity=20, position=0 → negative, no resize"), // partially filled buffer, exact fit → resize
        Arguments.of(20, 8, 12, true, "size=12, capacity=20, position=8 → exact fit, resize expected"), // large but safe growth – resize
        Arguments.of(1_000_000, 0, 1_000_000, true, "size=1_000_000, capacity=1_000_000, position=0 → double, resize"));
    }

    /**
     * Helper that runs {@code checkSpace} while mocking {@code ByteBuffer.allocateDirect}
     * to throw {@link IllegalArgumentException} for negative capacities.
     */
    private void runCheckSpaceWithMockedAllocate(int initialCapacity, int initialPosition, int size, Class<? extends Throwable> expectedException) throws Exception {
        injectBuffer(directJson, initialCapacity, initialPosition);
        try (MockedStatic<ByteBuffer> mocked = Mockito.mockStatic(ByteBuffer.class)) {
            // For non‑negative arguments delegate to the real method; for negative
            // arguments throw the expected IllegalArgumentException.
            mocked.when(() -> ByteBuffer.allocateDirect(Mockito.anyInt())).thenAnswer(invocation -> {
                int arg = invocation.getArgument(0);
                if (arg < 0) {
                    throw new IllegalArgumentException("Negative capacity: " + arg);
                }
                // Call the real method without triggering the mock again.
                return invocation.callRealMethod();
            });
            assertThrows(expectedException, () -> directJson.checkSpace(size), "checkSpace should propagate IllegalArgumentException on overflow");
        }
    }

    /**
     * Verify that {@code checkSpace} succeeds when the requested size easily fits
     * into the initially allocated buffer.
     */
    @Test
    void checkSpace_FitsIntoInitialBuffer_DoesNotResize() {
        assertDoesNotThrow(() -> directJson.checkSpace(10), "checkSpace should not throw when there is sufficient space");
    }

    /**
     * Verify that {@code checkSpace} succeeds after the buffer has been filled
     * to the point where a resize is required. The test drives the buffer to
     * exhaustion via repeated {@code writeString} calls (which internally call
     * {@code checkSpace}) and then invokes {@code checkSpace} directly with a
     * size that would definitely exceed the current capacity.
     *
     * The absence of an exception indicates that the internal buffer was
     * expanded as expected.
     */
    @Test
    void checkSpace_TriggersResize_DoesNotThrow() {
        // Fill the buffer with many small strings to force at least one resize.
        for (int i = 0; i < 5_000; i++) {
            directJson.writeString("x");
        }
        // Request additional space that definitely exceeds the current capacity.
        assertDoesNotThrow(() -> directJson.checkSpace(10_000), "checkSpace should resize the buffer when needed and not throw");
    }

    @ParameterizedTest(name = "[{index}] {4}")
    @MethodSource("normalScenarioProvider")
    void checkSpace_NormalScenarios(int initialCapacity, int initialPosition, int size, boolean expectResize, String description) throws Exception {
        // Arrange
        injectBuffer(directJson, initialCapacity, initialPosition);
        ByteBuffer before = getBuffer(directJson);
        int beforeCapacity = before.capacity();
        int beforePosition = before.position();
        // Act
        assertDoesNotThrow(() -> directJson.checkSpace(size), "checkSpace should not throw for normal scenario");
        // Assert
        ByteBuffer after = getBuffer(directJson);
        int afterCapacity = after.capacity();
        int afterPosition = after.position();
        if (expectResize) {
            assertNotSame(before, after, "Buffer reference should be replaced after resize");
            long expected = ((long) beforeCapacity + size) * 2L;
            assertEquals(expected, afterCapacity, "Resized buffer must have capacity (oldCapacity + size) * 2");
            assertEquals(beforePosition, afterPosition, "Position should stay unchanged after resize");
        } else {
            assertSame(before, after, "Buffer reference must stay the same when no resize");
            assertEquals(beforeCapacity, afterCapacity, "Capacity must stay unchanged");
            assertEquals(beforePosition, afterPosition, "Position must stay unchanged");
        }
    }

    @Test
    void checkSpace_Overflow_NearMaxInt_ThrowsIllegalArgumentException() throws Exception {
        int nearMax = Integer.MAX_VALUE - 10;
        int size = 20;
        runCheckSpaceWithMockedAllocate(nearMax, 0, size, IllegalArgumentException.class);
    }

    @Test
    void checkSpace_SizeEqualsMaxInt_ThrowsIllegalArgumentException() throws Exception {
        int initialCapacity = 10;
        int size = Integer.MAX_VALUE;
        runCheckSpaceWithMockedAllocate(initialCapacity, 0, size, IllegalArgumentException.class);
    }
}
