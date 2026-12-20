package ch.qos.logback.core.helpers;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link CyclicBuffer#resize(int)}.
 */
public class CyclicBuffer_resize_8_SBDTest {

    @Test
    public void testResize() {
        // --------------------------------------------------------------------
        // 1. Create a buffer of size 3 and fill it.
        // --------------------------------------------------------------------
        CyclicBuffer<String> buf = new CyclicBuffer<>(3);
        buf.add("a");
        buf.add("b");
        buf.add("c");

        assertEquals("initial length", 3, buf.length());
        assertThat(buf.get(0), Matchers.equalTo("a"));
        assertThat(buf.get(1), Matchers.equalTo("b"));
        assertThat(buf.get(2), Matchers.equalTo("c"));

        // --------------------------------------------------------------------
        // 2. Resize to a larger capacity (5) – existing elements must stay.
        // --------------------------------------------------------------------
        buf.resize(5);
        assertEquals("length after enlarging", 3, buf.length());
        assertThat(buf.get(0), Matchers.equalTo("a"));
        assertThat(buf.get(1), Matchers.equalTo("b"));
        assertThat(buf.get(2), Matchers.equalTo("c"));

        // --------------------------------------------------------------------
        // 3. Add two more elements; buffer should now hold five items.
        // --------------------------------------------------------------------
        buf.add("d");
        buf.add("e");
        assertEquals("length after adding more", 5, buf.length());
        assertThat(buf.get(0), Matchers.equalTo("a"));
        assertThat(buf.get(1), Matchers.equalTo("b"));
        assertThat(buf.get(2), Matchers.equalTo("c"));
        assertThat(buf.get(3), Matchers.equalTo("d"));
        assertThat(buf.get(4), Matchers.equalTo("e"));

        // --------------------------------------------------------------------
        // 4. Resize to a smaller capacity (2) – the *most recent* two elements
        //    must survive according to the implementation.
        // --------------------------------------------------------------------
        buf.resize(2);
        assertEquals("length after shrinking", 2, buf.length());
        assertThat(buf.get(0), Matchers.equalTo("d"));
        assertThat(buf.get(1), Matchers.equalTo("e"));
        try {
            buf.get(2);
            fail("Accessing index 2 should throw IndexOutOfBoundsException after shrink");
        } catch (IndexOutOfBoundsException ignored) {
            // expected
        }

        // --------------------------------------------------------------------
        // 5. Verify that a negative size triggers IllegalArgumentException.
        // --------------------------------------------------------------------
        try {
            buf.resize(-1);
            fail("Negative resize should throw IllegalArgumentException");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString("Negative array size [-1] not allowed."));
        }
    }
}
