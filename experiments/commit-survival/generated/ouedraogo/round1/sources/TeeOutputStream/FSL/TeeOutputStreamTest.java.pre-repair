package ch.qos.logback.core.testUtil;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.testUtil.TeeOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.IOException;

public class TeeOutputStreamTest {

    @Test
    public void toStringAndToByteArrayShouldBeEmptyWhenNoDataWritten() {
        TeeOutputStream tos = new TeeOutputStream(null);
        assertEquals("Empty stream should return empty string", "", tos.toString());
        assertArrayEquals("Empty stream should return empty byte array", new byte[0], tos.toByteArray());
    }

    @Test
    public void writeSingleByteShouldBeRecordedInBothBuffers_WhenTargetIsNonNull() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetCapture);
        TeeOutputStream tos = new TeeOutputStream(targetPS);

        tos.write('A'); // ASCII 65

        // Verify internal buffer
        assertEquals("Internal buffer should contain the written character", "A", tos.toString());
        assertArrayEquals("Internal byte array should match the written byte", new byte[] { 'A' }, tos.toByteArray());

        // Verify target PrintStream received the same byte
        assertArrayEquals("Target PrintStream should receive the same byte", new byte[] { 'A' }, targetCapture.toByteArray());
    }

    @Test
    public void writeMultipleBytesShouldAccumulateCorrectly() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetCapture);
        TeeOutputStream tos = new TeeOutputStream(targetPS);

        String data = "Hello, World!\n";
        for (char c : data.toCharArray()) {
            tos.write(c);
        }

        // Verify internal state
        assertEquals("Internal String should equal the original data", data, tos.toString());
        assertArrayEquals("Internal byte array should equal the original data bytes",
                data.getBytes(), tos.toByteArray());

        // Verify target PrintStream received the same data
        assertArrayEquals("Target PrintStream should have received identical bytes",
                data.getBytes(), targetCapture.toByteArray());
    }

    @Test
    public void writeWithNullTargetShouldNotThrowAndOnlyCaptureInternally() throws IOException {
        TeeOutputStream tos = new TeeOutputStream(null);
        String payload = "No target stream";

        for (char c : payload.toCharArray()) {
            tos.write(c);
        }

        // No exception should be thrown and internal buffers should contain the data
        assertEquals("Internal string should match payload when target is null", payload, tos.toString());
        assertArrayEquals("Internal byte array should match payload bytes when target is null",
                payload.getBytes(), tos.toByteArray());
    }

    @Test
    public void writeIntBeyondByteRangeShouldStoreOnlyLowOrderByte() throws IOException {
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetCapture);
        TeeOutputStream tos = new TeeOutputStream(targetPS);

        int value = 0x1234; // 4660 decimal, low-order byte is 0x34
        tos.write(value);

        byte expected = (byte) 0x34;
        assertArrayEquals("Only the low-order byte should be written to internal buffer",
                new byte[] { expected }, tos.toByteArray());
        assertArrayEquals("Only the low-order byte should be written to target PrintStream",
                new byte[] { expected }, targetCapture.toByteArray());
    }

    @Test
    public void toStringShouldReflectCurrentCharsetEncoding() throws IOException {
        // The default charset is used by ByteArrayOutputStream.toString()
        // Write characters that have different byte representations in UTF-8 vs ISO-8859-1
        ByteArrayOutputStream targetCapture = new ByteArrayOutputStream();
        PrintStream targetPS = new PrintStream(targetCapture);
        TeeOutputStream tos = new TeeOutputStream(targetPS);

        String unicode = "éøß"; // characters beyond basic ASCII
        for (char c : unicode.toCharArray()) {
            tos.write(c);
        }

        // Compare the string returned by toString() with the original string
        assertEquals("toString() should decode using the platform default charset", unicode, tos.toString());

        // Also verify that the raw bytes correspond to the same charset
        assertArrayEquals("Raw bytes should match the platform default encoding",
                unicode.getBytes(), tos.toByteArray());
    }
}
