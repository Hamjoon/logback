package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_size_8_STest {

    @Test
    public void testSize() {
        // A fresh ElementPath should have size 0
        ElementPath path = new ElementPath();
        assertEquals("Initial size should be 0", 0, path.size());

        // After pushing one element, size should be 1
        path.push("root");
        assertEquals("Size after one push should be 1", 1, path.size());

        // After pushing a second element, size should be 2
        path.push("child");
        assertEquals("Size after two pushes should be 2", 2, path.size());

        // Popping removes the last element, size should decrease
        path.pop();
        assertEquals("Size after one pop should be 1", 1, path.size());

        // Push several more elements and verify the cumulative size
        for (int i = 0; i < 5; i++) {
            path.push("elem" + i);
        }
        // We already had 1 element before the loop, plus 5 new ones = 6
        assertEquals("Size after pushing five more elements should be 6", 6, path.size());

        // Pop all elements one by one and ensure size reaches 0
        while (path.size() > 0) {
            path.pop();
        }
        assertEquals("Size after popping all elements should be 0", 0, path.size());
    }
}
