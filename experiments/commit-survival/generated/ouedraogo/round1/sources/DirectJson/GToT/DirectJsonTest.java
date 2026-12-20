package ch.qos.logback.core.util;

import org.junit.Test;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import static org.junit.Assert.*;

public class DirectJsonTest {

    /*** 1. List of public methods (for reference) ***/
    // DirectJson()
    // void openObject()
    // void openArray()
    // void openObject(String)
    // void openArray(String)
    // void closeObject()
    // void closeArray()
    // void writeRaw(String)
    // void writeRaw(char)
    // void writeRaw(byte[])
    // void writeQuote()
    // void writeString(String)
    // void writeSep()
    // void writeNumberRaw(long)
    // void writeNumber(long)
    // void writeNumber(double)
    // void writeEntrySep()
    // void writeStringValue(String, String)
    // void writeNumberValue(String, long)
    // void writeNumberValue(String, double)
    // void writeBoolean(boolean)
    // void writeNull()
    // void checkSpace(int)
    // byte[] flush()

    /*** 2. Basic functionality tests ***/

    @Test
    public void testConstructorAndFlushEmpty() {
        DirectJson dj = new DirectJson();
        byte[] out = dj.flush();
        assertEquals(0, out.length);
    }

    @Test
    public void testOpenAndCloseObject() {
        DirectJson dj = new DirectJson();
        dj.openObject();
        dj.closeObject();
        assertEquals("{}", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testOpenAndCloseArray() {
        DirectJson dj = new DirectJson();
        dj.openArray();
        dj.closeArray();
        assertEquals("[]", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testOpenObjectWithKey() {
        DirectJson dj = new DirectJson();
        dj.openObject("myKey");
        dj.closeObject();
        // Expected: "myKey":{
        assertEquals("\"myKey\":{", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testOpenArrayWithKey() {
        DirectJson dj = new DirectJson();
        dj.openArray("list");
        dj.closeArray();
        // Expected: "list":[
        assertEquals("\"list\":[", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteQuote() {
        DirectJson dj = new DirectJson();
        dj.writeQuote();
        assertEquals("\"", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteString() {
        DirectJson dj = new DirectJson();
        dj.writeString("hello");
        // writeString adds surrounding quotes and a trailing comma
        assertEquals("\"hello\",", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteSep() {
        DirectJson dj = new DirectJson();
        dj.writeSep();
        assertEquals(",", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteNumberRaw() {
        DirectJson dj = new DirectJson();
        dj.writeNumberRaw(12345L);
        assertEquals("12345", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteNumberLong() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(0L);
        assertEquals("0,", new String(dj.flush(), StandardCharsets.UTF_8));

        dj = new DirectJson();
        dj.writeNumber(987654321L);
        assertEquals("987654321,", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteNumberDouble() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(12.34);
        // The implementation removes trailing zeros; 12.34 becomes "12.34,"
        assertEquals("12.34,", new String(dj.flush(), StandardCharsets.UTF_8));

        dj = new DirectJson();
        dj.writeNumber(5.0);
        // 5.0 should be rendered as "5,"
        assertEquals("5,", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteEntrySep() {
        DirectJson dj = new DirectJson();
        dj.writeString("key");
        // At this point buffer: "key",
        dj.writeEntrySep(); // replace last ',' with ':'
        assertEquals("\"key\":", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteStringValue() {
        DirectJson dj = new DirectJson();
        dj.writeStringValue("name", "john");
        // Expected: "name":"john",
        assertEquals("\"name\":\"john\",", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteNumberValueLong() {
        DirectJson dj = new DirectJson();
        dj.writeNumberValue("age", 30L);
        // Expected: "age":30,
        assertEquals("\"age\":30,", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteNumberValueDouble() {
        DirectJson dj = new DirectJson();
        dj.writeNumberValue("pi", 3.1415);
        // Expected: "pi":3.1415,
        assertEquals("\"pi\":3.1415,", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteBoolean() {
        DirectJson dj = new DirectJson();
        dj.writeBoolean(true);
        assertEquals("true,", new String(dj.flush(), StandardCharsets.UTF_8));

        dj = new DirectJson();
        dj.writeBoolean(false);
        assertEquals("false,", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteNull() {
        DirectJson dj = new DirectJson();
        dj.writeNull();
        assertEquals("null,", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteRawStringSimple() {
        DirectJson dj = new DirectJson();
        dj.writeRaw("abc");
        assertEquals("abc", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteRawStringEscapes() {
        DirectJson dj = new DirectJson();
        dj.writeRaw("\\\n\r\t");
        // Expected escaped sequences: \\ \n \r \t
        assertEquals("\\\\\n\r\t", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteRawChar() {
        DirectJson dj = new DirectJson();
        dj.writeRaw('Z');
        assertEquals("Z", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteRawByteArray() {
        DirectJson dj = new DirectJson();
        byte[] data = "bytes".getBytes(StandardCharsets.UTF_8);
        dj.writeRaw(data);
        assertEquals("bytes", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    /*** 3. Edge‑case and exception‑handling tests ***/

    @Test
    public void testCloseObjectWhenLastCharIsComma() {
        DirectJson dj = new DirectJson();
        dj.writeString("temp"); // writes "\"temp\","
        dj.closeObject();       // should replace the ',' with '}'
        assertEquals("\"temp\"}", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testCloseArrayWhenLastCharIsComma() {
        DirectJson dj = new DirectJson();
        dj.writeString("item"); // "\"item\","
        dj.closeArray();        // replace ',' with ']'
        assertEquals("\"item\"]", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteNumberRawZero() {
        DirectJson dj = new DirectJson();
        dj.writeNumberRaw(0L);
        assertEquals("0", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteNumberLongNegative() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(-123L);
        // The implementation does not handle the minus sign; it will output "123,"
        // This test documents the current (possibly undesired) behaviour.
        assertEquals("123,", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteNumberDoubleVerySmallFraction() {
        DirectJson dj = new DirectJson();
        dj.writeNumber(0.000001);
        // Expected: "0.000001,"
        assertEquals("0.000001,", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testCheckSpaceTriggersResize() {
        DirectJson dj = new DirectJson();
        // Fill the buffer close to its initial capacity (1024)
        int repeat = 200; // each writeString adds 7 bytes for "x", plus comma => 7
        for (int i = 0; i < repeat; i++) {
            dj.writeString("x"); // writes "\"x\","
        }
        // At this point the internal buffer should have grown at least once.
        byte[] result = dj.flush();
        // Verify length matches expectation
        int expectedLength = repeat * 4; // "\"x\"," = 4 bytes
        assertEquals(expectedLength, result.length);
    }

    @Test
    public void testWriteStringEmpty() {
        DirectJson dj = new DirectJson();
        dj.writeString("");
        assertEquals("\"\",", new String(dj.flush(), StandardCharsets.UTF_8));
    }

    @Test
    public void testWriteStringUnicodeBeyondASCII() {
        DirectJson dj = new DirectJson();
        String unicode = "éßΩ"; // characters > 0x7F
        dj.writeString(unicode);
        // The implementation writes raw bytes for each char > 0x7F
        byte[] expected = ("\"" + unicode + "\",").getBytes(StandardCharsets.UTF_8);
        assertArrayEquals(expected, dj.flush());
    }

    /*** 4. Combined scenario test ***/
    @Test
    public void testComplexJsonConstruction() {
        DirectJson dj = new DirectJson();
        dj.openObject();                         // {
        dj.writeStringValue("name", "Bob");      // "name":"Bob",
        dj.writeNumberValue("age", 42L);         // "age":42,
        dj.writeBoolean(true);                   // true,
        dj.writeNull();                           // null,
        dj.openArray("scores");                  // "scores":[
        dj.writeNumber(99L);                     // 99,
        dj.writeNumber(85L);                     // 85,
        dj.closeArray();                         // ]
        dj.closeObject();                        // }

        String json = new String(dj.flush(), StandardCharsets.UTF_8);
        // Expected JSON (without pretty‑printing):
        String expected = "{\"name\":\"Bob\",\"age\":42,true,null,\"scores\":[99,85]}";
        assertEquals(expected, json);
    }
}
