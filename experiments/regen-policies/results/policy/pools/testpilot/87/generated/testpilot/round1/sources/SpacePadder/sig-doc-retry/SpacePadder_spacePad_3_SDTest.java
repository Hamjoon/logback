package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_spacePad_3_SDTest {

    @Test
    public void testSpacePad() {
        // Case 1: sbuf shorter than requested length – should be padded with spaces
        StringBuilder sb1 = new StringBuilder("abc");
        SpacePadder.spacePad(sb1, 5);
        // SpacePadder pads while length <= requested length, therefore 3 spaces are added
        assertEquals("abc   ", sb1.toString());

        // Case 2: sbuf already at the requested length – should receive one extra space
        StringBuilder sb2 = new StringBuilder("hello");
        SpacePadder.spacePad(sb2, 5);
        // One extra space is appended
        assertEquals("hello ", sb2.toString());

        // Case 3: sbuf longer than requested length – should remain unchanged
        StringBuilder sb3 = new StringBuilder("longerThanLength");
        SpacePadder.spacePad(sb3, 5);
        assertEquals("longerThanLength", sb3.toString());

        // Case 4: zero length request on an empty builder – should receive one space
        StringBuilder sb4 = new StringBuilder();
        SpacePadder.spacePad(sb4, 0);
        assertEquals(" ", sb4.toString());

        // Case 5: zero length request on a non‑empty builder – should remain unchanged
        StringBuilder sb5 = new StringBuilder("data");
        SpacePadder.spacePad(sb5, 0);
        assertEquals("data", sb5.toString());
    }
}
