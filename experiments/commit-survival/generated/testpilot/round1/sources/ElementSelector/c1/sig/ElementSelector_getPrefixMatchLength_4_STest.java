package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getPrefixMatchLength_4_STest {

    @Test
    public void testGetPrefixMatchLength() {
        // -----------------------------------------------------------------
        // 1. Selector is a prefix of the path – expect full selector length.
        // -----------------------------------------------------------------
        ElementSelector selector = new ElementSelector("configuration/appender");
        ElementPath path = new ElementPath();
        path.addElement("configuration");
        path.addElement("appender");
        path.addElement("file");               // extra element, not in selector
        int matchLength = selector.getPrefixMatchLength(path);
        assertEquals("Selector should match first two elements of the path", 2, matchLength);

        // -----------------------------------------------------------------
        // 2. Path is a prefix of the selector – expect path length.
        // -----------------------------------------------------------------
        ElementSelector selector2 = new ElementSelector("configuration/appender/file");
        ElementPath path2 = new ElementPath();
        path2.addElement("configuration");
        path2.addElement("appender");
        int matchLength2 = selector2.getPrefixMatchLength(path2);
        assertEquals("When selector is longer, match length should be the path size", 2, matchLength2);

        // -----------------------------------------------------------------
        // 3. Only the first element matches – expect length 1.
        // -----------------------------------------------------------------
        ElementSelector selector3 = new ElementSelector("configuration/logger");
        ElementPath path3 = new ElementPath();
        path3.addElement("configuration");
        path3.addElement("appender");
        int matchLength3 = selector3.getPrefixMatchLength(path3);
        assertEquals("Only the first element matches", 1, matchLength3);

        // -----------------------------------------------------------------
        // 4. No elements match – expect length 0.
        // -----------------------------------------------------------------
        ElementSelector selector4 = new ElementSelector("service");
        ElementPath path4 = new ElementPath();
        path4.addElement("configuration");
        path4.addElement("appender");
        int matchLength4 = selector4.getPrefixMatchLength(path4);
        assertEquals("No common prefix should yield 0", 0, matchLength4);
    }
}
