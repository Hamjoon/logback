package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SpacePadder_leftPad_1_SBTest {

    @Test
    public void testLeftPad() {
        // Case 1: null string, desired length > 0 -> only spaces
        StringBuilder sb1 = new StringBuilder();
        SpacePadder.leftPad(sb1, null, 5);
        assertEquals("     ", sb1.toString());

        // Case 2: non‑null string shorter than desired length -> spaces + string
        StringBuilder sb2 = new StringBuilder();
        SpacePadder.leftPad(sb2, "abc", 6);
        assertEquals("   abc", sb2.toString());

        // Case 3: string length equals desired length -> no padding, just the string
        StringBuilder sb3 = new StringBuilder();
        SpacePadder.leftPad(sb3, "hello", 5);
        assertEquals("hello", sb3.toString());

        // Case 4: string longer than desired length -> no padding, just the string
        StringBuilder sb4 = new StringBuilder();
        SpacePadder.leftPad(sb4, "longerString", 5);
        assertEquals("longerString", sb4.toString());

        // Case 5: desired length zero -> no padding, just the string (or nothing if null)
        StringBuilder sb5 = new StringBuilder();
        SpacePadder.leftPad(sb5, "x", 0);
        assertEquals("x", sb5.toString());

        StringBuilder sb6 = new StringBuilder();
        SpacePadder.leftPad(sb6, null, 0);
        assertEquals("", sb6.toString());
    }
}
