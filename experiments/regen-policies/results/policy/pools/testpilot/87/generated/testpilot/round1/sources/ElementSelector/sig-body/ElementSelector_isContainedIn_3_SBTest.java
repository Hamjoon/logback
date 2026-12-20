package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_isContainedIn_3_SBTest {

    @Test
    public void testIsContainedIn() {
        // 1. Null ElementPath should return false
        ElementSelector selector = new ElementSelector("any");
        assertFalse("isContainedIn(null) must return false", selector.isContainedIn(null));

        // 2. Positive case: selector string is part of the ElementPath's stable string
        ElementSelector selA = new ElementSelector("a");
        ElementPath path = new ElementPath();
        path.addElement("root");
        path.addElement("a"); // stable string will contain "a"
        assertTrue("Selector 'a' should be contained in path 'root/a'", selA.isContainedIn(path));

        // 3. Negative case: selector string is not part of the ElementPath's stable string
        ElementSelector selB = new ElementSelector("b");
        assertFalse("Selector 'b' should NOT be contained in path 'root/a'", selB.isContainedIn(path));
    }
}
