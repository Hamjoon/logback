package ch.qos.logback.core.testUtil;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;

import org.junit.Test;
import static org.junit.Assert.*;

public class TeeOutputStreamTest {

    /**
     * Verify that a single byte written to the TeeOutputStream is
     * forwarded to the target PrintStream and also recorded internally.
     */
    @Test
    public void testWriteSingleByteWithTarget() throws IOException {
        // arrange – a PrintStream backed by a ByteArrayOutputStream
        ByteArrayOutputStream targetBaos = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetBaos);
        TeeOutputStream tee = new TeeOutputStream(targetPS);

        // act
        tee.write('A'); // ASCII 65

        // assert – internal buffer contains the byte
        assertEquals("A", tee.toString());

        // assert – target PrintStream received the same byte
        assertEquals("A", targetBaos.toString());
    }

    /**
     * Verify that multiple bytes written sequentially are correctly
     * accumulated in both the internal buffer and the target stream.
     */
    @Test
    public void testWriteMultipleBytes() throws IOException {
        ByteArrayOutputStream targetBaos = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetBaos);
        TeeOutputStream tee = new TeeOutputStream(targetPS);

        byte[] data = "Hello, Tee!".getBytes(); // include punctuation and space

        for (byte b : data) {
            tee.write(b);
        }

        // internal representation
        assertEquals("Hello, Tee!", tee.toString());

        // target representation
        assertEquals("Hello, Tee!", targetBaos.toString());

        // byte‑array view must match the original data
        assertArrayEquals(data, tee.toByteArray());
    }

    /**
     * The constructor may receive a {@code null} PrintStream.
     * In this case the stream should still collect data internally
     * without throwing a NullPointerException.
     */
    @Test
    public void testWriteWithNullTarget() throws IOException {
        TeeOutputStream tee = new TeeOutputStream(null);

        byte[] data = {0x41, 0x42, 0x43}; // 'A','B','C'

        for (byte b : data) {
            tee.write(b);
        }

        // internal buffer should contain the data
        assertEquals("ABC", tee.toString());

        // no exception should have been thrown; nothing to check on target side
    }

    /**
     * Verify that only the low eight bits of an {@code int} are written.
     * This mimics the contract of {@link OutputStream#write(int)}.
     */
    @Test
    public void testWriteIntHigherThan255() throws IOException {
        ByteArrayOutputStream targetBaos = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetBaos);
        TeeOutputStream tee = new TeeOutputStream(targetPS);

        // 0x123 = 291 decimal; low byte is 0x23 (35 decimal, '#')
        tee.write(0x123);

        // internal and target should both contain only the low byte
        assertEquals("#", tee.toString());
        assertEquals("#", targetBaos.toString());
        assertArrayEquals(new byte[] { 0x23 }, tee.toByteArray());
    }

    /**
     * Ensure that {@code toString()} and {@code toByteArray()} remain
     * consistent after a series of writes, including empty writes.
     */
    @Test
    public void testToStringAndToByteArrayConsistency() throws IOException {
        TeeOutputStream tee = new TeeOutputStream(null);

        // initially empty
        assertEquals("", tee.toString());
        assertArrayEquals(new byte[0], tee.toByteArray());

        // write a mixture of characters
        String payload = "JUnit4-Test!";
        for (char c : payload.toCharArray()) {
            tee.write(c);
        }

        // verify string representation
        assertEquals(payload, tee.toString());

        // verify byte array representation
        assertArrayEquals(payload.getBytes(), tee.toByteArray());
    }
}
