package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_fullPathMatch_1_SBTest {

    @Test
    public void testFullPathMatch() {
        // selector that expects the exact path a/b/c
        ElementSelector selector = new ElementSelector("a/b/c");

        // ---- matching case -------------------------------------------------
        ElementPath matchingPath = new ElementPath();
        matchingPath.addElement("a");
        matchingPath.addElement("b");
        matchingPath.addElement("c");
        assertTrue("Exact match should return true", selector.fullPathMatch(matchingPath));

        // ---- size‑mismatch case --------------------------------------------
        ElementPath shortPath = new ElementPath();
        shortPath.addElement("a");
        shortPath.addElement("b"); // only two elements instead of three
        assertFalse("Different size should return false", selector.fullPathMatch(shortPath));

        // ---- element‑mismatch case -----------------------------------------
        ElementPath differentPath = new ElementPath();
        differentPath.addElement("a");
        differentPath.addElement("x"); // second element differs
        differentPath.addElement("c");
        assertFalse("Different element should return false", selector.fullPathMatch(differentPath));
    }
}
