package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getPrefixMatchLength_4_SDTest {

    /**
     * Helper that builds an {@link ElementPath} from the supplied element names.
     */
    private static ElementPath buildPath(String... elements) {
        ElementPath path = new ElementPath();
        for (String e : elements) {
            path.addElement(e);
        }
        return path;
    }

    @Test
    public void testGetPrefixMatchLength() {
        // selector: a/b/c
        ElementSelector selector = new ElementSelector("a/b/c");

        // path: a/b/x  -> common prefix a/b (length 2)
        ElementPath path1 = buildPath("a", "b", "x");
        assertEquals(2, selector.getPrefixMatchLength(path1));

        // path: a/b   -> selector longer, common prefix a/b (length 2)
        ElementPath path2 = buildPath("a", "b");
        assertEquals(2, selector.getPrefixMatchLength(path2));

        // path: a/b/c/d/e -> selector is a prefix, common prefix a/b/c (length 3)
        ElementPath path3 = buildPath("a", "b", "c", "d", "e");
        assertEquals(3, selector.getPrefixMatchLength(path3));

        // selector: x/y
        ElementSelector selector2 = new ElementSelector("x/y");
        // path: a/b -> no common prefix (length 0)
        ElementPath path4 = buildPath("a", "b");
        assertEquals(0, selector2.getPrefixMatchLength(path4));

        // selector: (empty) matches nothing, length should be 0 for any path
        ElementSelector emptySelector = new ElementSelector("");
        ElementPath anyPath = buildPath("any", "thing");
        assertEquals(0, emptySelector.getPrefixMatchLength(anyPath));
    }
}
