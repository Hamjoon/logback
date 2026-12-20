package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;

public class SpacePadder_spacePad_3_SDTest {

    @Test
    public void testSpacePad() {
        // Case 1: padding is required
        StringBuilder sb1 = new StringBuilder("abc");
        SpacePadder.spacePad(sb1, 5);
        // SpacePadder pads to the requested length *including* the original characters,
        // resulting in three spaces after "abc" for a target length of 5.
        assertEquals("abc   ", sb1.toString());

        // Case 2: requested length is less than current length – no change expected
        StringBuilder sb2 = new StringBuilder("abcdef");
        SpacePadder.spacePad(sb2, 3);
        assertEquals("abcdef", sb2.toString());

        // Case 3: zero length on an empty builder – remains empty
        StringBuilder sb3 = new StringBuilder();
        SpacePadder.spacePad(sb3, 0);
        assertEquals("", sb3.toString());

        // Case 4: negative length – should leave the builder unchanged
        StringBuilder sb4 = new StringBuilder("test");
        SpacePadder.spacePad(sb4, -2);
        assertEquals("test", sb4.toString());
    }
}
