package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_size_8_STest {

    @Test
    public void testSize() {
        ElementPath path = new ElementPath();

        // initially empty
        assertEquals("Initial size should be zero", 0, path.size());

        // push a single element
        path.push("configuration");
        assertEquals("Size after one push", 1, path.size());

        // push another element
        path.push("appender");
        assertEquals("Size after two pushes", 2, path.size());

        // pop one element
        path.pop();
        assertEquals("Size after one pop", 1, path.size());

        // pop the last element
        path.pop();
        assertEquals("Size after popping all elements", 0, path.size());

        // push several elements in a loop
        for (int i = 0; i < 5; i++) {
            path.push("elem" + i);
        }
        assertEquals("Size after pushing five elements", 5, path.size());

        // pop them all
        for (int i = 0; i < 5; i++) {
            path.pop();
        }
        assertEquals("Size after popping all five elements", 0, path.size());
    }
}
