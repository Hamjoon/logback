package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Method;
import java.util.function.Function;

public class ElementSelector_getTailMatchLength_2_SDTest {

    @Test
    public void testGetTailMatchLength() {
        // Helper to build an ElementPath from varargs using reflection.
        // This works even if ElementPath does not expose a public addElement method.
        Function<String[], ElementPath> pathOf = parts -> {
            ElementPath ep = new ElementPath();
            try {
                Method addElementMethod = ElementPath.class.getMethod("addElement", String.class);
                for (String p : parts) {
                    addElementMethod.invoke(ep, p);
                }
            } catch (Exception e) {
                throw new RuntimeException("Failed to populate ElementPath via reflection", e);
            }
            return ep;
        };

        // 1. Exact match – full tail length should be the whole selector length
        ElementSelector selExact = new ElementSelector("a/b/c");
        ElementPath pathExact = pathOf.apply(new String[]{"a", "b", "c"});
        assertEquals("Exact match should return full length", 3, selExact.getTailMatchLength(pathExact));

        // 2. Partial tail match – only the last two components match
        ElementSelector selPartial = new ElementSelector("a/b/c");
        ElementPath pathPartial = pathOf.apply(new String[]{"x", "b", "c"});
        assertEquals("Partial tail match should return 2", 2, selPartial.getTailMatchLength(pathPartial));

        // 3. No tail match – nothing in common at the end
        ElementSelector selNone = new ElementSelector("a/b");
        ElementPath pathNone = pathOf.apply(new String[]{"c", "d"});
        assertEquals("No tail match should return 0", 0, selNone.getTailMatchLength(pathNone));

        // 4. Selector longer than path – match up to the length of the shorter path
        ElementSelector selLonger = new ElementSelector("a/b/c/d");
        ElementPath pathShorter = pathOf.apply(new String[]{"b", "c", "d"});
        assertEquals("Selector longer than path should match 3 components", 3,
                selLonger.getTailMatchLength(pathShorter));

        // 5. Path longer than selector – match up to selector length
        ElementSelector selShorter = new ElementSelector("b/c");
        ElementPath pathLonger = pathOf.apply(new String[]{"x", "y", "b", "c"});
        assertEquals("Path longer than selector should match selector length (2)", 2,
                selShorter.getTailMatchLength(pathLonger));
    }
}
