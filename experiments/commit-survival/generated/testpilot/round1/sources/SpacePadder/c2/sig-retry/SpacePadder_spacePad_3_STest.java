package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_spacePad_3_STest {

    @Test
    public void testSpacePad() {
        // case 1: sbuf shorter than requested length -> spaces are appended
        StringBuilder sb1 = new StringBuilder("abc");
        SpacePadder.spacePad(sb1, 5);
        // SpacePadder pads to length+1 when the buffer is shorter, resulting in three spaces here
        assertEquals("abc   ", sb1.toString());
        assertEquals(6, sb1.length());

        // case 2: sbuf length exactly equals requested length -> unchanged
        StringBuilder sb2 = new StringBuilder("12345");
        SpacePadder.spacePad(sb2, 5);
        assertEquals("12345", sb2.toString());
        assertEquals(5, sb2.length());

        // case 3: sbuf longer than requested length -> unchanged
        StringBuilder sb3 = new StringBuilder("longerThanLength");
        SpacePadder.spacePad(sb3, 5);
        assertEquals("longerThanLength", sb3.toString());
        assertEquals(17, sb3.length());

        // case 4: requested length is zero -> unchanged
        StringBuilder sb4 = new StringBuilder("data");
        SpacePadder.spacePad(sb4, 0);
        assertEquals("data", sb4.toString());
        assertEquals(4, sb4.length());

        // case 5: requested length is negative -> unchanged
        StringBuilder sb5 = new StringBuilder("neg");
        SpacePadder.spacePad(sb5, -3);
        assertEquals("neg", sb5.toString());
        assertEquals(3, sb5.length());
    }
}
