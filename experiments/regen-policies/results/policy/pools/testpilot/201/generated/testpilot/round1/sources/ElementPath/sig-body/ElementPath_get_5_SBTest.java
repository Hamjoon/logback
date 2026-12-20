package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_get_5_SBTest {

    @Test
    public void testGet() {
        // create a fresh ElementPath instance
        ElementPath path = new ElementPath();

        // populate it with known parts – the public API provides add(String)
        path.add("first");
        path.add("second");

        // verify that get(int) returns the expected element for valid indices
        assertEquals("first", path.get(0));
        assertEquals("second", path.get(1));

        // verify that an out‑of‑range index results in IndexOutOfBoundsException
        try {
            path.get(2);
            fail("Expected IndexOutOfBoundsException for index 2");
        } catch (IndexOutOfBoundsException e) {
            // expected exception – test passes
        }
    }
}
