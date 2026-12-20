package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Collections;

/**
 * Tests for {@link ElementSelector#hashCode()}.
 * <p>
 * The contract of {@code hashCode()} requires that equal objects produce the same
 * hash code. This test creates two {@code ElementSelector} instances that are
 * equal (same element name and no attributes) and verifies that their hash codes
 * are identical. It also creates a different selector and checks that its hash
 * code is not equal to the first one, which is the expected behaviour for
 * typical implementations.
 * </p>
 */
public class ElementSelector_hashCode_6_STest {

    @Test
    public void testHashCode() {
        // Two selectors with the same element name should be equal and thus have the same hash code.
        ElementSelector selectorA = new ElementSelector("myElement");
        ElementSelector selectorB = new ElementSelector("myElement");

        // Ensure both selectors have an empty attribute map (the default state)
        selectorA.setAttributeMap(Collections.emptyMap());
        selectorB.setAttributeMap(Collections.emptyMap());

        assertEquals("Hash codes must be equal for equal selectors",
                selectorA.hashCode(), selectorB.hashCode());

        // A selector with a different element name should (normally) have a different hash code.
        ElementSelector selectorC = new ElementSelector("otherElement");
        selectorC.setAttributeMap(Collections.emptyMap());

        // It's possible (though extremely unlikely) for two different objects to have the same hash code.
        // The assertion is written to fail only when the hash codes are unexpectedly identical.
        assertNotEquals("Hash codes should differ for different selectors",
                selectorA.hashCode(), selectorC.hashCode());
    }
}
