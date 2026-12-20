package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Arrays;
import java.util.List;
import java.util.ArrayList;
import java.util.Collections;

/**
 * Tests the protected {@code toStableString()} method of {@link ElementPath}.
 * A small concrete subclass is used to expose the method for testing.
 */
public class ElementPath_toStableString_9_SBTest {

    /**
     * Simple subclass that makes the protected {@code toStableString()} method
     * publicly accessible and allows direct initialization of the {@code partList}
     * field (which is protected in the original class).
     */
    private static class TestableElementPath extends ElementPath {
        TestableElementPath(List<String> parts) {
            // The superclass stores the parts in a protected field named {@code partList}
            // which is declared as an {@code ArrayList<String>}. Convert the incoming list
            // to an {@code ArrayList} to satisfy the type requirement.
            this.partList = new ArrayList<>(parts);
        }

        /** Exposes the protected method for the test. */
        public String exposeToStableString() {
            return super.toStableString();
        }
    }

    @Test
    public void testToStableString() {
        // Test with a non‑empty list of parts.
        List<String> parts = Arrays.asList("configuration", "appender", "file");
        TestableElementPath path = new TestableElementPath(parts);
        String stable = path.exposeToStableString();
        assertEquals("[configuration][appender][file]", stable);

        // Test with an empty list – should yield an empty string.
        TestableElementPath emptyPath = new TestableElementPath(Collections.emptyList());
        assertEquals("", emptyPath.exposeToStableString());
    }
}
