package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getPrefixMatchLength_4_STest {

    @Test
    public void testGetPrefixMatchLength() {
        // selector that matches the first two elements of the path
        ElementSelector selector = new ElementSelector("configuration/appender");
        ElementPath path = new ElementPath();
        path.addElement("configuration");
        path.addElement("appender");
        path.addElement("file");
        assertEquals("Prefix length should be 2 (configuration/appender)", 2,
                selector.getPrefixMatchLength(path));

        // selector that matches only the first element
        ElementSelector selector2 = new ElementSelector("configuration/logger");
        ElementPath path2 = new ElementPath();
        path2.addElement("configuration");
        path2.addElement("appender");
        assertEquals("Prefix length should be 1 (only configuration matches)", 1,
                selector2.getPrefixMatchLength(path2));

        // selector that does not match any element
        ElementSelector selector3 = new ElementSelector("root");
        ElementPath path3 = new ElementPath();
        path3.addElement("configuration");
        path3.addElement("appender");
        assertEquals("Prefix length should be 0 (no match)", 0,
                selector3.getPrefixMatchLength(path3));

        // selector longer than the path but fully matches the path
        ElementSelector selector4 = new ElementSelector("configuration/appender/file/encoder");
        ElementPath path4 = new ElementPath();
        path4.addElement("configuration");
        path4.addElement("appender");
        path4.addElement("file");
        assertEquals("Prefix length should be 3 (path fully matches selector prefix)", 3,
                selector4.getPrefixMatchLength(path4));
    }
}
