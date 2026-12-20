package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getTailMatchLength_2_STest {

    @Test
    public void testGetTailMatchLength() {
        // selector with three elements: a/b/c
        ElementSelector selector = new ElementSelector("a/b/c");

        // Path that ends with the same three elements: x/a/b/c
        ElementPath path1 = new ElementPath();
        path1.add("x");
        path1.add("a");
        path1.add("b");
        path1.add("c");
        // Expect full tail match of length 3
        assertEquals(3, selector.getTailMatchLength(path1));

        // Path that is shorter than the selector: a/b
        ElementPath path2 = new ElementPath();
        path2.add("a");
        path2.add("b");
        // No tail can match because selector is longer; expect 0
        assertEquals(0, selector.getTailMatchLength(path2));

        // Path that shares only the last element: x/y/c
        ElementPath path3 = new ElementPath();
        path3.add("x");
        path3.add("y");
        path3.add("c");
        // Only the last element matches, so tail length should be 1
        assertEquals(1, selector.getTailMatchLength(path3));

        // Completely unrelated path: p/q/r
        ElementPath path4 = new ElementPath();
        path4.add("p");
        path4.add("q");
        path4.add("r");
        // No matching tail
        assertEquals(0, selector.getTailMatchLength(path4));
    }
}
