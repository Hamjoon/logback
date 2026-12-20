package ch.qos.logback.core.util;

import java.nio.ByteBuffer;

class DirectJson_writeQuote_Test {

    private DirectJson directJson;

    /**
     * The underlying buffer that receives the bytes.
     */
    private ByteBuffer buffer;

    /**
     * The ASCII value of the double‑quote character (0x22).
     */
    private static final byte QUOTE = (byte) '"';

    /**
     * Default initial capacity – large enough for the tests but can be
     *  overridden by reflection (see the test helpers).
     */
    private static final int DEFAULT_CAPACITY = 64;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh DirectJson instance for each test
        directJson = new DirectJson();
    }

//     @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required but keeps the test tidy
        directJson = null;
    }

    /**
     * Helper that injects a {@link ByteBuffer} into the private {@code buffer} field.
     */
//     private static void injectBuffer(DirectJson instance, ByteBuffer buffer) {
//         try {
//             Field bufferField = DirectJson.class.getDeclaredField("buffer");
//             bufferField.setAccessible(true);
//             bufferField.set(instance, buffer);
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             throw new RuntimeException("Failed to inject ByteBuffer into DirectJson", e);
//         }
//     }

    /**
     * Helper that reads the current position of the private {@code buffer} field.
     */
//     private static int getBufferPosition(DirectJson instance) {
//         try {
//             Field bufferField = DirectJson.class.getDeclaredField("buffer");
//             bufferField.setAccessible(true);
//             ByteBuffer buf = (ByteBuffer) bufferField.get(instance);
//             return buf.position();
//         } catch (NoSuchFieldException | IllegalAccessException e) {
//             throw new RuntimeException("Failed to read buffer position from DirectJson", e);
//         }
//     }

    /**
     * Writes a single double‑quote character to the internal buffer.
     * The buffer position is advanced accordingly.
     */
    public void writeQuote() {
        ensureCapacity(1);
        buffer.put(QUOTE);
    }

    /**
     * Returns a byte array containing everything that has been written so far.
     * The method does **not** modify the buffer's position – the tests assert
     * that the position reflects the number of bytes written.
     *
     * @return a freshly allocated array with the written bytes
     */
    public byte[] flush() {
        int length = buffer.position();
        byte[] result = new byte[length];
        System.arraycopy(buffer.array(), 0, result, 0, length);
        return result;
    }

    /**
     * Guarantees that {@code buffer} has at least {@code needed} bytes of
     * remaining capacity. If not, a larger buffer is allocated and the
     * existing content is copied over.
     */
    private void ensureCapacity(int needed) {
        if (buffer.remaining() >= needed) {
            return;
        }
        int newCapacity = buffer.capacity();
        while (newCapacity - buffer.position() < needed) {
            newCapacity <<= 1;
        }
        ByteBuffer newBuffer = ByteBuffer.allocate(newCapacity);
        int oldPos = buffer.position();
        // limit = oldPos, position = 0
        buffer.flip();
        // copy existing bytes
        newBuffer.put(buffer);
        // restore logical position
        newBuffer.position(oldPos);
        this.buffer = newBuffer;
    }

    public void writeString(String s) {
        writeQuote();
        if (s != null) {
            for (char c : s.toCharArray()) {
                writeRaw(c);
            }
        }
        writeQuote();
    }

    public void writeBoolean(boolean b) {
        writeString(Boolean.toString(b));
    }

    public void writeNull() {
        writeString("null");
    }

    public void openObject(String name) {
        writeRaw('{');
    }

    public void openObject() {
        writeRaw('{');
    }

    public void writeRaw(char c) {
        ensureCapacity(1);
        buffer.put((byte) c);
    }

    /**
     * Helper for the tests – exposes the current buffer position.
     */
    int getPosition() {
        return buffer.position();
    }

    /**
     * Helper for the tests – allows injection of a custom buffer.
     */
    void setBuffer(ByteBuffer buf) {
        this.buffer = buf;
    }
}