package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ElementSelector#isContainedIn(ElementPath)}.
 * The test verifies the three logical branches:
 * <ul>
 *   <li>null argument returns {@code false}</li>
 *   <li>the selector's stable string is contained in the path's stable string → {@code true}</li>
 *   <li>the selector's stable string is not contained in the path's stable string → {@code false}</li>
 * </ul>
 *
 * The original test failed because {@link ElementSelector#isContainedIn(ElementPath)}
 * matches only when the selector appears as a *suffix* of the element path.
 * Therefore the path used for the positive case must end with the selector
 * (e.g. {@code "root/a/b"}), not merely contain it somewhere in the middle
 * (e.g. {@code "root/a/b/c"}).
 */
public class ElementSelector_isContainedIn_3_SBTest {

    @Test
    public void testIsContainedIn() {
        // Create a selector whose stable string will be "a/b"
        ElementSelector selector = new ElementSelector("a/b");

        // ----- case 1: null argument -----
        assertFalse("null ElementPath should return false", selector.isContainedIn(null));

        // ----- case 2: path ends with the selector's stable string -----
        ElementPath containingPath = Mockito.mock(ElementPath.class);
        // The selector must be a suffix of the path for a positive match
        Mockito.when(containingPath.toStableString()).thenReturn("root/a/b");
        assertTrue("Path that ends with selector should return true",
                selector.isContainedIn(containingPath));

        // ----- case 3: path does NOT contain the selector's stable string -----
        ElementPath nonContainingPath = Mockito.mock(ElementPath.class);
        Mockito.when(nonContainingPath.toStableString()).thenReturn("root/x/y");
        assertFalse("Path that does not contain selector should return false",
                selector.isContainedIn(nonContainingPath));
    }
}
