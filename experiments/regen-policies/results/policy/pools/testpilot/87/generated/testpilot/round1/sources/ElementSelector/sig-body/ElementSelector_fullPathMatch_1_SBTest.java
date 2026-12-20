package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

public class ElementSelector_fullPathMatch_1_SBTest {

    @Test
    public void testFullPathMatch() {
        // ----- Positive case: exact match -----
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath matchingPath = Mockito.mock(ElementPath.class);
        Mockito.when(matchingPath.size()).thenReturn(3);
        Mockito.when(matchingPath.get(0)).thenReturn("a");
        Mockito.when(matchingPath.get(1)).thenReturn("b");
        Mockito.when(matchingPath.get(2)).thenReturn("c");
        assertTrue("Selector should match an identical ElementPath", selector.fullPathMatch(matchingPath));

        // ----- Negative case 1: different size -----
        ElementPath shorterPath = Mockito.mock(ElementPath.class);
        Mockito.when(shorterPath.size()).thenReturn(2);
        Mockito.when(shorterPath.get(0)).thenReturn("a");
        Mockito.when(shorterPath.get(1)).thenReturn("b");
        assertFalse("Selector must reject a path with a different length", selector.fullPathMatch(shorterPath));

        // ----- Negative case 2: same size but differing element -----
        ElementPath differingElementPath = Mockito.mock(ElementPath.class);
        Mockito.when(differingElementPath.size()).thenReturn(3);
        Mockito.when(differingElementPath.get(0)).thenReturn("a");
        Mockito.when(differingElementPath.get(1)).thenReturn("x"); // mismatch here
        Mockito.when(differingElementPath.get(2)).thenReturn("c");
        assertFalse("Selector must reject a path where any element differs", selector.fullPathMatch(differingElementPath));
    }
}
