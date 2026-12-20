package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getPrefixMatchLength_4_SDTest {

    @Test
    public void testGetPrefixMatchLength() {
        // ----- case 1: selector is a proper prefix of the path -----
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath path = new ElementPath();
        path.addElement("a");
        path.addElement("b");
        path.addElement("c");
        path.addElement("d"); // extra element beyond the selector
        int matchLength = selector.getPrefixMatchLength(path);
        assertEquals("Prefix match length should be 3 when selector is a proper prefix", 3, matchLength);

        // ----- case 2: selector diverges from the path -----
        ElementSelector selector2 = new ElementSelector("a/b/x");
        int matchLength2 = selector2.getPrefixMatchLength(path);
        assertEquals("Prefix match length should stop at the first mismatch (2 components)", 2, matchLength2);

        // ----- case 3: selector is longer than the path -----
        ElementSelector selector3 = new ElementSelector("a/b/c/d/e");
        ElementPath shortPath = new ElementPath();
        shortPath.addElement("a");
        shortPath.addElement("b");
        shortPath.addElement("c");
        int matchLength3 = selector3.getPrefixMatchLength(shortPath);
        assertEquals("When selector is longer, match length equals the length of the shorter (path) prefix", 3, matchLength3);
    }
}
