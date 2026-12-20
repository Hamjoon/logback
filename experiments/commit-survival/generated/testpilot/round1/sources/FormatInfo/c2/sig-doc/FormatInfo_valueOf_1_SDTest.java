package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.FormatInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class FormatInfo_valueOf_1_SDTest {

    @Test
    public void testValueOf() {
        // Simple integer – only minimum length is set
        FormatInfo fi1 = FormatInfo.valueOf("5");
        assertEquals("min length for \"5\"", 5, fi1.getMinLength());
        assertEquals("max length for \"5\" should be Integer.MAX_VALUE", Integer.MAX_VALUE, fi1.getMaxLength());
        assertFalse("left align for \"5\" should be false", fi1.isLeftAlign());

        // Only maximum length – min defaults to 0
        FormatInfo fi2 = FormatInfo.valueOf(".7");
        assertEquals("min length for \".7\" should be 0", 0, fi2.getMinLength());
        assertEquals("max length for \".7\"", 7, fi2.getMaxLength());
        assertFalse("left align for \".7\" should be false", fi2.isLeftAlign());

        // Both min and max
        FormatInfo fi3 = FormatInfo.valueOf("5.7");
        assertEquals("min length for \"5.7\"", 5, fi3.getMinLength());
        assertEquals("max length for \"5.7\"", 7, fi3.getMaxLength());
        assertFalse("left align for \"5.7\" should be false", fi3.isLeftAlign());

        // Left‑aligned with both min and max (negative sign indicates left alignment)
        FormatInfo fi4 = FormatInfo.valueOf("-5.7");
        assertEquals("min length for \"-5.7\"", 5, fi4.getMinLength());
        assertEquals("max length for \"-5.7\"", 7, fi4.getMaxLength());
        assertTrue("left align for \"-5.7\" should be true", fi4.isLeftAlign());

        // Invalid format should throw IllegalArgumentException
        try {
            FormatInfo.valueOf("invalid");
            fail("Expected IllegalArgumentException for input \"invalid\"");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Edge case: empty string – also illegal
        try {
            FormatInfo.valueOf("");
            fail("Expected IllegalArgumentException for empty input");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
