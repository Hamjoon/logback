package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ElementSelector_fullPathMatch_1_SBTest {

    @Test
    public void testFullPathMatch() {
        // Create a selector that expects the exact path "a/b/c"
        ElementSelector selector = new ElementSelector("a/b/c");

        // ---------- case 1: exact match ----------
        ElementPath matchingPath = mock(ElementPath.class);
        when(matchingPath.size()).thenReturn(3);
        when(matchingPath.get(0)).thenReturn("a");
        when(matchingPath.get(1)).thenReturn("b");
        when(matchingPath.get(2)).thenReturn("c");

        assertTrue("fullPathMatch should return true for an identical path", selector.fullPathMatch(matchingPath));

        // ---------- case 2: same size but different element ----------
        ElementPath differentElementPath = mock(ElementPath.class);
        when(differentElementPath.size()).thenReturn(3);
        when(differentElementPath.get(0)).thenReturn("a");
        when(differentElementPath.get(1)).thenReturn("b");
        when(differentElementPath.get(2)).thenReturn("x"); // mismatch at last element

        assertFalse("fullPathMatch should return false when an element differs", selector.fullPathMatch(differentElementPath));

        // ---------- case 3: different size ----------
        ElementPath shorterPath = mock(ElementPath.class);
        when(shorterPath.size()).thenReturn(2);
        when(shorterPath.get(0)).thenReturn("a");
        when(shorterPath.get(1)).thenReturn("b");

        assertFalse("fullPathMatch should return false when the path sizes differ", selector.fullPathMatch(shorterPath));
    }
}
