package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getTailMatchLength_2_SBDTest {

    @Test
    public void testGetTailMatchLength() {
        // selector with three components
        ElementSelector selectorA = new ElementSelector("a/b/c");
        // selector that shares only the last component
        ElementSelector selectorB = new ElementSelector("x/y/c");
        // selector that is identical to selectorA
        ElementSelector selectorC = new ElementSelector("a/b/c");
        // selector that shares the last two components
        ElementSelector selectorD = new ElementSelector("z/b/c");

        // 1. Full match – all three components are equal
        assertEquals("Full tail match should be 3", 3,
                selectorA.getTailMatchLength(selectorC));

        // 2. Only the last component matches
        assertEquals("Only last component matches, tail length should be 1", 1,
                selectorA.getTailMatchLength(selectorB));

        // 3. Last two components match
        assertEquals("Last two components match, tail length should be 2", 2,
                selectorA.getTailMatchLength(selectorD));

        // 4. Null argument – contract specifies 0
        assertEquals("Null argument should yield 0", 0,
                selectorA.getTailMatchLength(null));

        // 5. Empty selector (no parts) – should never match any tail
        ElementSelector emptySelector = new ElementSelector("");
        assertEquals("Empty selector should have tail match length 0", 0,
                emptySelector.getTailMatchLength(selectorA));
    }
}
