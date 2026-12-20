package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_spacePad_3_STest {

    @Test
    public void testSpacePad() {
        // Pad when the current length is less than the requested length
        // SpacePadder adds one extra space beyond the requested length,
        // so we expect three spaces after "abc" when requesting length 5.
        StringBuilder sb1 = new StringBuilder("abc");
        SpacePadder.spacePad(sb1, 5);
        assertEquals("abc   ", sb1.toString());

        // No padding when the current length equals the requested length
        StringBuilder sb2 = new StringBuilder("abcd");
        SpacePadder.spacePad(sb2, 4);
        assertEquals("abcd", sb2.toString());

        // No padding when the current length exceeds the requested length
        StringBuilder sb3 = new StringBuilder("abcdef");
        SpacePadder.spacePad(sb3, 4);
        assertEquals("abcdef", sb3.toString());

        // Zero length request should leave the builder unchanged
        StringBuilder sb4 = new StringBuilder("");
        SpacePadder.spacePad(sb4, 0);
        assertEquals("", sb4.toString());

        // Negative length request should also leave the builder unchanged
        StringBuilder sb5 = new StringBuilder("x");
        SpacePadder.spacePad(sb5, -3);
        assertEquals("x", sb5.toString());
    }
}
