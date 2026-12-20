package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.SpacePadder;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class SpacePadder_leftPad_1_STest {

    @Test
    public void testLeftPad() {
        // case 1: desired length greater than the string length -> left padding with spaces
        StringBuilder buf1 = new StringBuilder();
        SpacePadder.leftPad(buf1, "abc", 5);
        assertThat(buf1.toString(), is("  abc")); // two spaces + "abc"

        // case 2: desired length equal to the string length -> no padding
        StringBuilder buf2 = new StringBuilder();
        SpacePadder.leftPad(buf2, "hello", 5);
        assertThat(buf2.toString(), is("hello"));

        // case 3: desired length smaller than the string length -> string is appended unchanged
        StringBuilder buf3 = new StringBuilder();
        SpacePadder.leftPad(buf3, "longerString", 4);
        assertThat(buf3.toString(), is("longerString"));
    }
}
