package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ElementPath_toStableString_9_STest {

    /**
     * Subclass that makes the protected {@code toStableString()} method
     * visible for testing.
     */
    private static class TestableElementPath extends ElementPath {
        /** expose the protected method */
        String stableString() {
            return super.toStableString();
        }

        /** expose the public addElement method (if it is protected) */
        void add(String element) {
            super.addElement(element);
        }
    }

    @Test
    public void testToStableString() {
        // arrange – create a path with a few elements
        TestableElementPath path = new TestableElementPath();
        path.add("configuration");
        path.add("appender");
        path.add("file");

        // act – obtain the stable string twice
        String first = path.stableString();
        String second = path.stableString();

        // assert – the result must be stable (identical on repeated calls)
        assertThat(first, is(equalTo(second)));

        // assert – the stable string must contain the elements in order,
        // separated by '/' (the format used by ElementPath)
        assertThat(first, containsString("configuration"));
        assertThat(first, containsString("appender"));
        assertThat(first, containsString("file"));
        assertThat(first, containsString("/"));

        // a simple sanity check: the stable string should start with the first element
        assertTrue(first.startsWith("configuration"));
    }
}
