package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_fullPathMatch_1_SBTest {

    @Test
    public void testFullPathMatch() {
        // selector that expects the exact path a/b/c
        ElementSelector selector = new ElementSelector("a/b/c");

        // ---- matching case -------------------------------------------------
        ElementPath matchingPath = new ElementPath();
        matchingPath.add("a");
        matchingPath.add("b");
        matchingPath.add("c");
        assertTrue("Exact match should return true", selector.fullPathMatch(matchingPath));

        // ---- size‑mismatch case --------------------------------------------
        ElementPath shortPath = new ElementPath();
        shortPath.add("a");
        shortPath.add("b"); // only two elements instead of three
        assertFalse("Different size should return false", selector.fullPathMatch(shortPath));

        // ---- element‑mismatch case -----------------------------------------
        ElementPath differentPath = new ElementPath();
        differentPath.add("a");
        differentPath.add("x"); // second element differs
        differentPath.add("c");
        assertFalse("Different element should return false", selector.fullPathMatch(differentPath));
    }
}
