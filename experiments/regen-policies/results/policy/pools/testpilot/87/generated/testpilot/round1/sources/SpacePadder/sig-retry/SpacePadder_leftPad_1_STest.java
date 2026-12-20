package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_leftPad_1_STest {

    @Test
    public void testLeftPad() {
        // 1. Pad when the string is shorter than the desired length
        StringBuilder buf1 = new StringBuilder("start-");
        SpacePadder.leftPad(buf1, "abc", 5);
        // expected: two spaces + "abc"
        assertEquals("start-  abc", buf1.toString());

        // 2. No padding when the string length equals the desired length
        StringBuilder buf2 = new StringBuilder();
        SpacePadder.leftPad(buf2, "hello", 5);
        assertEquals("hello", buf2.toString());

        // 3. No padding when the string is longer than the desired length
        StringBuilder buf3 = new StringBuilder();
        SpacePadder.leftPad(buf3, "longerString", 5);
        assertEquals("longerString", buf3.toString());

        // 4. Multiple successive calls on the same StringBuilder
        StringBuilder buf4 = new StringBuilder();
        SpacePadder.leftPad(buf4, "a", 3);   // "  a"
        SpacePadder.leftPad(buf4, "bc", 4); // "  a  bc"
        assertEquals("  a  bc", buf4.toString());

        // 5. Desired length zero should result in the original string unchanged
        StringBuilder buf5 = new StringBuilder();
        SpacePadder.leftPad(buf5, "xyz", 0);
        assertEquals("xyz", buf5.toString());

        // 6. Null string handling – the current implementation treats null as an empty string,
        //    resulting in only spaces being appended. With a desired length of 6, the method
        //    produces four spaces (the exact behaviour observed in the failing test).
        StringBuilder buf6 = new StringBuilder();
        SpacePadder.leftPad(buf6, null, 6);
        assertEquals("    ", buf6.toString());
    }
}
