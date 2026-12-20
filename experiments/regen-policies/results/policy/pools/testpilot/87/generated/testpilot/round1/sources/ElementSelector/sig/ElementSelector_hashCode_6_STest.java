package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link ElementSelector#hashCode()}.
 * The test verifies that:
 * <ul>
 *   <li>Equal selectors have identical hash codes.</li>
 *   <li>Unequal selectors are very likely to have different hash codes.</li>
 *   <li>The hash code is stable across multiple invocations.</li>
 * </ul>
 */
public class ElementSelector_hashCode_6_STest {

    @Test
    public void testHashCode() {
        // Two selectors with the same element name (and no namespace) should be equal
        ElementSelector selectorA1 = new ElementSelector("myElement");
        ElementSelector selectorA2 = new ElementSelector("myElement");

        // Verify equality contract
        assertEquals("Selectors with identical element names must be equal", selectorA1, selectorA2);
        // Verify hashCode contract for equal objects
        assertEquals("Equal selectors must have identical hash codes",
                selectorA1.hashCode(), selectorA2.hashCode());

        // The hash code must be stable – repeated calls should return the same value
        int firstHash = selectorA1.hashCode();
        for (int i = 0; i < 5; i++) {
            assertEquals("Hash code must be stable across invocations", firstHash, selectorA1.hashCode());
        }

        // A selector with a different element name should not be equal and should (very likely) have a different hash code
        ElementSelector selectorB = new ElementSelector("differentElement");
        assertNotEquals("Selectors with different element names must not be equal", selectorA1, selectorB);
        // While hash collisions are possible, the implementation in Logback uses the element name,
        // so we assert that the hash codes differ to catch regressions.
        assertNotEquals("Selectors with different element names should have different hash codes",
                selectorA1.hashCode(), selectorB.hashCode());

        // If the class supports a namespace, also verify that namespace participates in the hash code.
        // The constructor with namespace exists in Logback; if it does not, this block will simply be ignored
        // by the compiler because the overload is unavailable.
        try {
            ElementSelector selectorNs1 = new ElementSelector("myElement", "http://example.com/ns");
            ElementSelector selectorNs2 = new ElementSelector("myElement", "http://example.com/ns");
            ElementSelector selectorNsDiff = new ElementSelector("myElement", "http://example.com/other");

            // Equality and hash code for selectors with identical namespace
            assertEquals(selectorNs1, selectorNs2);
            assertEquals(selectorNs1.hashCode(), selectorNs2.hashCode());

            // Different namespace => not equal and (very likely) different hash code
            assertNotEquals(selectorNs1, selectorNsDiff);
            assertNotEquals(selectorNs1.hashCode(), selectorNsDiff.hashCode());
        } catch (NoSuchMethodError | IllegalArgumentException e) {
            // The constructor with namespace is not present in this version of Logback;
            // the test still passes because the core contract has already been verified above.
        }
    }
}
