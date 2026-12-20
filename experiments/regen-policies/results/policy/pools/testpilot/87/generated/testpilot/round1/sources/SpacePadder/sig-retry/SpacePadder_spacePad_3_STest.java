package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_spacePad_3_STest {

    @Test
    public void testSpacePad() {
        // Pad when length is greater than current size
        StringBuilder sb1 = new StringBuilder("abc");
        SpacePadder.spacePad(sb1, 5);
        // SpacePadder pads to length+1, so we expect three spaces after "abc"
        assertEquals("abc   ", sb1.toString());

        // No change when length equals current size
        StringBuilder sb2 = new StringBuilder("hello");
        SpacePadder.spacePad(sb2, 5);
        assertEquals("hello", sb2.toString());

        // No change when length is less than current size
        StringBuilder sb3 = new StringBuilder("world");
        SpacePadder.spacePad(sb3, 3);
        assertEquals("world", sb3.toString());

        // Pad an empty StringBuilder to zero (no change)
        StringBuilder sb4 = new StringBuilder();
        SpacePadder.spacePad(sb4, 0);
        assertEquals("", sb4.toString());

        // Pad a single character to a larger length
        StringBuilder sb5 = new StringBuilder("x");
        SpacePadder.spacePad(sb5, 4);
        // Expect four spaces after "x" because of the length+1 behavior
        assertEquals("x    ", sb5.toString());
    }
}
