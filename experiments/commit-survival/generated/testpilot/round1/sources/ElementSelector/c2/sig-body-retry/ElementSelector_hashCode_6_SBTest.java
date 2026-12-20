package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Verifies that {@link ElementSelector#hashCode()} is case‑insensitive,
 * consistent across calls and differs for distinct selector contents.
 */
public class ElementSelector_hashCode_6_SBTest {

    @Test
    public void testHashCode() {
        // Create two selectors that contain the same strings differing only by case.
        // The constructor accepts a slash‑separated path; this is the public API.
        ElementSelector selector1 = new ElementSelector("ABC/def");
        ElementSelector selector2 = new ElementSelector("abc/DEF");

        // hashCode must be case‑insensitive, therefore both selectors should yield the same value.
        assertEquals(
                "Hash codes should be equal for case‑insensitive content",
                selector1.hashCode(),
                selector2.hashCode()
        );

        // Create a third selector with different content; its hashCode should differ.
        ElementSelector selector3 = new ElementSelector("abc/ghi");

        assertThat(
                "Hash code should differ for different content",
                selector1.hashCode(),
                Matchers.not(Matchers.equalTo(selector3.hashCode()))
        );

        // Verify that repeated invocations return a consistent value.
        int firstCall = selector1.hashCode();
        assertEquals(
                "Hash code must be consistent across multiple calls",
                firstCall,
                selector1.hashCode()
        );
        assertEquals(
                "Hash code must be consistent across multiple calls",
                firstCall,
                selector1.hashCode()
        );
    }
}
