package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getTailMatchLength_2_SDTest {

    @Test
    public void testGetTailMatchLength() {
        // 1. Exact match
        ElementSelector selectorExact = new ElementSelector("configuration/appender");
        ElementPath pathExact = new ElementPath();
        pathExact.add("configuration");
        pathExact.add("appender");
        assertEquals("Exact match should return full length", 2,
                selectorExact.getTailMatchLength(pathExact));

        // 2. Selector longer than path – mismatch at the very end
        ElementSelector selectorLonger = new ElementSelector("configuration/appender/file");
        ElementPath pathShort = new ElementPath();
        pathShort.add("configuration");
        pathShort.add("appender");
        assertEquals("Selector longer than path with mismatching tail should return 0", 0,
                selectorLonger.getTailMatchLength(pathShort));

        // 3. Path longer than selector – matching tail
        ElementSelector selectorShort = new ElementSelector("appender/file");
        ElementPath pathLong = new ElementPath();
        pathLong.add("configuration");
        pathLong.add("appender");
        pathLong.add("file");
        assertEquals("Path longer than selector with matching tail should return selector length", 2,
                selectorShort.getTailMatchLength(pathLong));

        // 4. No common tail
        ElementSelector selectorNoMatch = new ElementSelector("logger");
        ElementPath pathNoMatch = new ElementPath();
        pathNoMatch.add("appender");
        assertEquals("No common tail should return 0", 0,
                selectorNoMatch.getTailMatchLength(pathNoMatch));

        // 5. Partial tail match
        ElementSelector selectorPartial = new ElementSelector("service/handler");
        ElementPath pathPartial = new ElementPath();
        pathPartial.add("application");
        pathPartial.add("service");
        pathPartial.add("handler");
        assertEquals("Partial tail match should count only matching end components", 2,
                selectorPartial.getTailMatchLength(pathPartial));
    }
}
