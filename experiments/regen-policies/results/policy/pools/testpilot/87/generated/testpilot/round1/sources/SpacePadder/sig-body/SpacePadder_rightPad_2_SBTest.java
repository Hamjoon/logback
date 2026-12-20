package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SpacePadder_rightPad_2_SBTest {

    @Test
    public void testRightPad() {
        // 1. null string, desired length 5 -> 5 spaces
        StringBuilder sb = new StringBuilder();
        SpacePadder.rightPad(sb, null, 5);
        assertEquals(5, sb.length());
        assertThat(sb.toString(), Matchers.equalTo("     "));

        // 2. empty string, desired length 3 -> 3 spaces
        sb.setLength(0);
        SpacePadder.rightPad(sb, "", 3);
        assertEquals(3, sb.length());
        assertThat(sb.toString(), Matchers.equalTo("   "));

        // 3. string shorter than desired length
        sb.setLength(0);
        SpacePadder.rightPad(sb, "ab", 5);
        assertEquals(5, sb.length());
        assertThat(sb.toString(), Matchers.equalTo("ab   "));

        // 4. string equal to desired length (no padding)
        sb.setLength(0);
        SpacePadder.rightPad(sb, "abcd", 4);
        assertEquals(4, sb.length());
        assertThat(sb.toString(), Matchers.equalTo("abcd"));

        // 5. string longer than desired length (no padding, string unchanged)
        sb.setLength(0);
        SpacePadder.rightPad(sb, "longer", 3);
        assertEquals(6, sb.length());
        assertThat(sb.toString(), Matchers.equalTo("longer"));
    }
}
