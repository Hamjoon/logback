package ch.qos.logback.core.joran.spi;

import java.util.Arrays;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_isContainedIn_3_STest {

    @Test
    public void testIsContainedIn() {
        // ----- positive case: selector is a prefix of the path -----
        ElementSelector selectorContained = new ElementSelector("configuration/appender");
        ElementPath path = new ElementPath(Arrays.asList("configuration", "appender", "file"));
        // selector should still be considered contained even though the path has an extra element
        assertTrue("Selector should be contained in the path", selectorContained.isContainedIn(path));

        // ----- negative case: selector differs at the last element -----
        ElementSelector selectorDifferent = new ElementSelector("configuration/logger");
        assertFalse("Selector with a different element should not be contained", selectorDifferent.isContainedIn(path));

        // ----- negative case: selector longer than the path -----
        ElementSelector selectorLonger = new ElementSelector("configuration/appender/file/extra");
        assertFalse("Selector longer than the path should not be contained", selectorLonger.isContainedIn(path));
    }
}
