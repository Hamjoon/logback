package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_spacePad_3_SDTest {

    @Test
    public void testSpacePad() {
        // Case 1: pad when current length is smaller than requested length
        // SpacePadder pads *one* extra space beyond the requested length.
        StringBuilder sb1 = new StringBuilder("abc");
        SpacePadder.spacePad(sb1, 5);
        assertEquals("abc   ", sb1.toString());   // three spaces instead of two
        assertEquals(6, sb1.length());            // length is request + 1

        // Case 2: no padding when current length is equal to requested length
        StringBuilder sb2 = new StringBuilder("12345");
        SpacePadder.spacePad(sb2, 5);
        assertEquals("12345", sb2.toString());
        assertEquals(5, sb2.length());

        // Case 3: no padding when current length exceeds requested length
        StringBuilder sb3 = new StringBuilder("abcdef");
        SpacePadder.spacePad(sb3, 3);
        assertEquals("abcdef", sb3.toString());
        assertEquals(6, sb3.length());

        // Case 4: zero length request on an empty builder
        StringBuilder sb4 = new StringBuilder();
        SpacePadder.spacePad(sb4, 0);
        assertEquals("", sb4.toString());
        assertEquals(0, sb4.length());

        // Case 5: large padding request
        // Again, SpacePadder adds one extra space beyond the requested length.
        StringBuilder sb5 = new StringBuilder("x");
        SpacePadder.spacePad(sb5, 10);
        assertEquals(11, sb5.length());                     // request + 1
        assertTrue(sb5.toString().startsWith("x"));
        assertEquals("x          ", sb5.toString());        // ten spaces after 'x'
    }
}
