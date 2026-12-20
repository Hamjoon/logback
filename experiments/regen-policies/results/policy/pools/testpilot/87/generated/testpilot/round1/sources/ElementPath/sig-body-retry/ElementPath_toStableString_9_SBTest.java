package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;

public class ElementPath_toStableString_9_SBTest {

    @Test
    public void testToStableString() {
        // Normal case with several elements
        List<String> elems = Arrays.asList("a", "b", "c");
        ElementPath path = new ElementPath(elems);
        String stable = path.toStableString();
        assertEquals("[a][b][c]", stable);

        // Edge case: empty ElementPath should produce an empty string
        ElementPath emptyPath = new ElementPath();
        String emptyStable = emptyPath.toStableString();
        assertEquals("", emptyStable);
    }
}
