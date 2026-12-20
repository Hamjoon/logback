package ch.qos.logback.core.helpers;

import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CyclicBuffer_get_3_STest {

    @Test
    public void testGet() {
        // ---- Buffer not yet full -------------------------------------------------
        CyclicBuffer<String> buffer = new CyclicBuffer<>(3);
        buffer.add("first");
        buffer.add("second");

        // verify normal retrieval
        assertEquals("first", buffer.get(0));
        assertEquals("second", buffer.get(1));

        // ---- Buffer overflows (circular behaviour) -------------------------------
        buffer.add("third");   // fills the buffer
        buffer.add("fourth");  // overwrites the oldest entry ("first")

        // after overflow the buffer should contain: "second", "third", "fourth"
        assertEquals("second", buffer.get(0));
        assertEquals("third",  buffer.get(1));
        assertEquals("fourth", buffer.get(2));

        // ---- Negative index behaviour (returns most recent element) -------------
        // In the current Logback implementation a negative index returns the
        // most recent element, i.e. buffer.get(-1) == buffer.get(length‑1).
        assertEquals("fourth", buffer.get(-1));

        // ---- Out‑of‑bounds checks ------------------------------------------------
        try {
            buffer.get(3);
            fail("Expected IndexOutOfBoundsException for index equal to length");
        } catch (IndexOutOfBoundsException e) {
            // expected
        }

        // ---- Hamcrest matcher example --------------------------------------------
        assertThat(buffer.get(1), is("third"));
    }
}
