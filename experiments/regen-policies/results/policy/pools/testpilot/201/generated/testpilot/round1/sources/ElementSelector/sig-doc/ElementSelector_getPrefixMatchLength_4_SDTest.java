package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ElementSelector#getPrefixMatchLength(ElementPath)}.
 */
public class ElementSelector_getPrefixMatchLength_4_SDTest {

    @Test
    public void testGetPrefixMatchLength() {
        // 1. Exact prefix match with extra components in the path
        ElementSelector selector1 = new ElementSelector("configuration/appender");
        ElementPath path1 = new ElementPath();
        path1.addElement("configuration");
        path1.addElement("appender");
        path1.addElement("file"); // extra component
        assertEquals("Prefix length should be 2 (configuration, appender)", 2,
                selector1.getPrefixMatchLength(path1));

        // 2. No common prefix
        ElementSelector selector2 = new ElementSelector("configuration/appender");
        ElementPath path2 = new ElementPath();
        path2.addElement("appender");
        path2.addElement("configuration");
        assertEquals("Prefix length should be 0 when there is no common start", 0,
                selector2.getPrefixMatchLength(path2));

        // 3. Selector longer than the path – match up to the length of the path
        ElementSelector selector3 = new ElementSelector("configuration/appender/file");
        ElementPath path3 = new ElementPath();
        path3.addElement("configuration");
        path3.addElement("appender");
        assertEquals("Prefix length should be 2 (the whole path matches)", 2,
                selector3.getPrefixMatchLength(path3));

        // 4. Identical selector and path – full match
        ElementSelector selector4 = new ElementSelector("root/child/grandchild");
        ElementPath path4 = new ElementPath();
        path4.addElement("root");
        path4.addElement("child");
        path4.addElement("grandchild");
        assertEquals("Full match should return the total number of components", 3,
                selector4.getPrefixMatchLength(path4));
    }
}
