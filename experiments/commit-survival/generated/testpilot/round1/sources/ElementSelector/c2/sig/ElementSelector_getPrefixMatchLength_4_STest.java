package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Arrays;

/**
 * Tests for {@link ElementSelector#getPrefixMatchLength(ElementPath)}.
 *
 * The test covers several typical scenarios:
 * <ul>
 *   <li>Path longer than the selector but sharing a common prefix.</li>
 *   <li>Path exactly equal to the selector.</li>
 *   <li>Path diverging after the first element.</li>
 *   <li>Path with no common elements.</li>
 * </ul>
 */
public class ElementSelector_getPrefixMatchLength_4_STest {

    @Test
    public void testGetPrefixMatchLength() {
        // Selector that expects "configuration/appender"
        ElementSelector selector = new ElementSelector("configuration/appender");

        // 1. Path longer than selector but with the same first two elements.
        ElementPath longerPath = new ElementPath(
                Arrays.asList("configuration", "appender", "file"));
        assertEquals(
                "Prefix length should be 2 when the first two elements match",
                2,
                selector.getPrefixMatchLength(longerPath));

        // 2. Path exactly equal to the selector.
        ElementPath exactPath = new ElementPath(
                Arrays.asList("configuration", "appender"));
        assertEquals(
                "Prefix length should be 2 when the path exactly matches the selector",
                2,
                selector.getPrefixMatchLength(exactPath));

        // 3. Path diverges after the first element.
        ElementPath divergingPath = new ElementPath(
                Arrays.asList("configuration", "logger"));
        assertEquals(
                "Prefix length should be 1 when only the first element matches",
                1,
                selector.getPrefixMatchLength(divergingPath));

        // 4. Path with no common elements.
        ElementPath unrelatedPath = new ElementPath(
                Arrays.asList("statusListener"));
        assertEquals(
                "Prefix length should be 0 when there is no matching element",
                0,
                selector.getPrefixMatchLength(unrelatedPath));
    }
}
