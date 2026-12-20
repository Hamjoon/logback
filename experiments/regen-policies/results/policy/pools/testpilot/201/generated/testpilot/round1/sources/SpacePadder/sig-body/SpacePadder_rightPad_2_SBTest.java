package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SpacePadder_rightPad_2_SBTest {

    @Test
    public void testRightPad() {
        // 1. s is null, desiredLength > 0 -> only spaces
        StringBuilder sb1 = new StringBuilder();
        SpacePadder.rightPad(sb1, null, 5);
        assertEquals("     ", sb1.toString());

        // 2. s is empty string, desiredLength > 0 -> only spaces
        StringBuilder sb2 = new StringBuilder();
        SpacePadder.rightPad(sb2, "", 3);
        assertEquals("   ", sb2.toString());

        // 3. s shorter than desiredLength -> s + spaces
        StringBuilder sb3 = new StringBuilder();
        SpacePadder.rightPad(sb3, "abc", 6);
        assertEquals("abc   ", sb3.toString());

        // 4. s exactly desiredLength -> s unchanged, no padding
        StringBuilder sb4 = new StringBuilder();
        SpacePadder.rightPad(sb4, "hello", 5);
        assertEquals("hello", sb4.toString());

        // 5. s longer than desiredLength -> s unchanged, no padding
        StringBuilder sb5 = new StringBuilder();
        SpacePadder.rightPad(sb5, "longerString", 5);
        assertEquals("longerString", sb5.toString());

        // 6. desiredLength zero -> only s (or nothing if s null)
        StringBuilder sb6 = new StringBuilder();
        SpacePadder.rightPad(sb6, "test", 0);
        assertEquals("test", sb6.toString());

        // 7. desiredLength negative -> behaves like zero (no padding)
        StringBuilder sb7 = new StringBuilder();
        SpacePadder.rightPad(sb7, "neg", -2);
        assertEquals("neg", sb7.toString());

        // 8. Verify that the method does not modify the original StringBuilder beyond expectation
        StringBuilder sb8 = new StringBuilder("prefix-");
        SpacePadder.rightPad(sb8, "mid", 8); // "mid" length 3, desired 8 => 5 spaces
        assertEquals("prefix-mid     ", sb8.toString());
    }
}
