package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_spacePad_3_SDTest {

    @Test
    public void testSpacePad() {
        // 1. Pad when current length is smaller than the requested length
        // SpacePadder pads while the current length is *less than or equal* to the target,
        // therefore a request of 5 characters for a 3‑character string results in 3 spaces.
        StringBuilder sb1 = new StringBuilder("abc");
        SpacePadder.spacePad(sb1, 5);
        assertEquals("abc   ", sb1.toString());

        // 2. No padding when current length is already greater than the requested length
        StringBuilder sb2 = new StringBuilder("abcdef");
        SpacePadder.spacePad(sb2, 3);
        assertEquals("abcdef", sb2.toString());

        // 3. No padding when requested length is zero
        StringBuilder sb3 = new StringBuilder();
        SpacePadder.spacePad(sb3, 0);
        assertEquals("", sb3.toString());

        // 4. No padding when requested length is negative (should be a no‑op)
        StringBuilder sb4 = new StringBuilder("x");
        SpacePadder.spacePad(sb4, -5);
        assertEquals("x", sb4.toString());
    }
}
