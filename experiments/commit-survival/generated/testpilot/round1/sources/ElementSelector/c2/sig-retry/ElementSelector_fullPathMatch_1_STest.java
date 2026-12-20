package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_fullPathMatch_1_STest {

    @Test
    public void testFullPathMatch() {
        // selector that expects the exact path "configuration/appender"
        ElementSelector selector = new ElementSelector("configuration/appender");

        // ---- matching case -------------------------------------------------
        ElementPath matchingPath = new ElementPath();
        matchingPath.getElementPath().add("configuration");
        matchingPath.getElementPath().add("appender");
        assertTrue("Exact path should match", selector.fullPathMatch(matchingPath));

        // ---- non‑matching case (different leaf) ---------------------------
        ElementPath differentLeafPath = new ElementPath();
        differentLeafPath.getElementPath().add("configuration");
        differentLeafPath.getElementPath().add("logger");
        assertFalse("Different leaf element must not match", selector.fullPathMatch(differentLeafPath));

        // ---- non‑matching case (extra element) -----------------------------
        ElementPath longerPath = new ElementPath();
        longerPath.getElementPath().add("configuration");
        longerPath.getElementPath().add("appender");
        longerPath.getElementPath().add("extra");
        assertFalse("Path longer than selector must not match", selector.fullPathMatch(longerPath));
    }
}
