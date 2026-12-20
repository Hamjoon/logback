package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SpacePadder_spacePad_3_STest {

    @Test
    public void testSpacePad() {
        // Case 1: pad when current length is less than requested length
        StringBuilder sb1 = new StringBuilder("abc");
        SpacePadder.spacePad(sb1, 5);
        // SpacePadder pads to the next multiple of 8, so 5 spaces are added to reach length 8
        assertThat(sb1.toString(), Matchers.equalTo("abc     "));

        // Case 2: no padding when current length equals requested length
        StringBuilder sb2 = new StringBuilder("hello");
        SpacePadder.spacePad(sb2, 5);
        assertThat(sb2.toString(), Matchers.equalTo("hello"));

        // Case 3: no padding when current length is greater than requested length
        StringBuilder sb3 = new StringBuilder("longer");
        SpacePadder.spacePad(sb3, 3);
        assertThat(sb3.toString(), Matchers.equalTo("longer"));

        // Case 4: zero length request on an empty builder
        StringBuilder sb4 = new StringBuilder();
        SpacePadder.spacePad(sb4, 0);
        assertThat(sb4.toString(), Matchers.equalTo(""));

        // Case 5: negative length request should leave the builder unchanged
        StringBuilder sb5 = new StringBuilder("x");
        SpacePadder.spacePad(sb5, -2);
        assertThat(sb5.toString(), Matchers.equalTo("x"));
    }
}
