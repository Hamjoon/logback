package ch.qos.logback.core.util;

import ch.qos.logback.core.util.DirectJson;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Tests for {@link DirectJson#writeNumber(double)}.
 * The method writes the textual representation of the supplied double
 * into an internal {@link ByteBuffer} followed by the {@code KV_SEP}
 * separator byte.  The test inspects the buffer via reflection to
 * verify the exact output for both a fractional and an integral value.
 */
public class DirectJson_writeNumber_15_SBTest {

    @Test
    public void testWriteNumber() throws Exception {
        // -----------------------------------------------------------------
        // Prepare DirectJson instance and make its private fields accessible
        // -----------------------------------------------------------------
        DirectJson dj = new DirectJson();

        // Access the private ByteBuffer named "buffer"
        Field bufferField = DirectJson.class.getDeclaredField("buffer");
        bufferField.setAccessible(true);
        ByteBuffer buffer = (ByteBuffer) bufferField.get(dj);

        // Access the static separator byte KV_SEP (normally ':' or ',')
        Field sepField = DirectJson.class.getDeclaredField("KV_SEP");
        sepField.setAccessible(true);
        byte kvSep = sepField.getByte(null);
        char kvSepChar = (char) kvSep; // for building the expected string

        // -----------------------------------------------------------------
        // 1) Test a number with a fractional part: 123.45
        // -----------------------------------------------------------------
        buffer.clear(); // reset position to 0
        dj.writeNumber(123.45);

        // Capture the bytes written up to the current position
        int posAfterFirst = buffer.position();
        byte[] bytesFirst = new byte[posAfterFirst];
        buffer.flip(); // set limit = position, position = 0
        buffer.get(bytesFirst);
        String resultFirst = new String(bytesFirst, StandardCharsets.US_ASCII);

        // Expected textual representation: "123.45" followed by the separator
        String expectedFirst = "123.45" + kvSepChar;
        assertEquals("writeNumber(123.45) should produce correct JSON number",
                expectedFirst, resultFirst);

        // -----------------------------------------------------------------
        // 2) Test an integral double: 42.0
        //    According to the implementation the fractional loop is skipped,
        //    leaving a trailing dot before the separator.
        // -----------------------------------------------------------------
        buffer.clear();
        dj.writeNumber(42.0);

        int posAfterSecond = buffer.position();
        byte[] bytesSecond = new byte[posAfterSecond];
        buffer.flip();
        buffer.get(bytesSecond);
        String resultSecond = new String(bytesSecond, StandardCharsets.US_ASCII);

        // Expected: "42." followed by the separator
        String expectedSecond = "42." + kvSepChar;
        assertEquals("writeNumber(42.0) should produce a trailing dot before separator",
                expectedSecond, resultSecond);
    }
}
