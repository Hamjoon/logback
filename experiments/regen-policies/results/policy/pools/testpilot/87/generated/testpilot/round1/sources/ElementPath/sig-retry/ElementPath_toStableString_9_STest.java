package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ElementPath_toStableString_9_STest {

    /**
     * Subclass that makes the protected {@code toStableString()} method
     * visible for testing and provides a way to add elements regardless of
     * the exact name of the underlying mutator method.
     */
    private static class TestableElementPath extends ElementPath {

        /** expose the protected method */
        String stableString() {
            return super.toStableString();
        }

        /** add an element to the path – works even if the original method name
         *  changes between Logback versions. */
        void add(String element) {
            // First try the historically‑named protected method.
            try {
                java.lang.reflect.Method m = ElementPath.class
                        .getDeclaredMethod("addElement", String.class);
                m.setAccessible(true);
                m.invoke(this, element);
                return;
            } catch (NoSuchMethodException ignored) {
                // fall‑through to the next attempt
            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            // If the above does not exist, try a method named simply "add".
            try {
                java.lang.reflect.Method m = ElementPath.class
                        .getDeclaredMethod("add", String.class);
                m.setAccessible(true);
                m.invoke(this, element);
            } catch (Exception e) {
                throw new RuntimeException("Unable to add element to ElementPath", e);
            }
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
