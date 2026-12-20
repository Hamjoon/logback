package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getTailMatchLength_2_STest {

    @Test
    public void testGetTailMatchLength() {
        // ---- Case 1: exact match -------------------------------------------------
        ElementSelector selectorExact = new ElementSelector("configuration/appender");
        ElementPath pathExact = new ElementPath();
        // use the public accessor to the underlying list
        pathExact.getElementList().add("configuration");
        pathExact.getElementList().add("appender");
        // The selector and the path are identical, so the whole selector matches the tail.
        assertEquals("Exact match should return full selector length",
                2, selectorExact.getTailMatchLength(pathExact));

        // ---- Case 2: selector is a suffix of the path ----------------------------
        ElementPath pathWithExtra = new ElementPath();
        pathWithExtra.getElementList().add("configuration");
        pathWithExtra.getElementList().add("appender");
        pathWithExtra.getElementList().add("file");
        // The selector "configuration/appender" is NOT a suffix of the path
        // because the last element of the path is "file". Hence no tail matches.
        assertEquals("Non‑matching tail should return 0",
                0, selectorExact.getTailMatchLength(pathWithExtra));

        // ---- Case 3: selector longer than path but shares a suffix -------------
        ElementSelector selectorLong = new ElementSelector("a/b/c");
        ElementPath shortPath = new ElementPath();
        shortPath.getElementList().add("b");
        shortPath.getElementList().add("c");
        // The selector's last two elements ("b","c") match the whole path,
        // so the tail match length should be 2.
        assertEquals("Selector longer than path but sharing suffix should return matching length",
                2, selectorLong.getTailMatchLength(shortPath));

        // ---- Case 4: completely unrelated paths -----------------------------------
        ElementPath unrelatedPath = new ElementPath();
        unrelatedPath.getElementList().add("x");
        unrelatedPath.getElementList().add("y");
        // No common suffix with selector "a/b/c".
        assertEquals("Unrelated paths should return 0",
                0, selectorLong.getTailMatchLength(unrelatedPath));
    }
}
