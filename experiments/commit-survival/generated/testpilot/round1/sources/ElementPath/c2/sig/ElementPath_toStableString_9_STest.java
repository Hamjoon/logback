package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Method;

/**
 * Test for {@link ElementPath#toStableString()}.
 * The protected method is exercised via a subclass that exposes it.
 */
public class ElementPath_toStableString_9_STest {

    /**
     * Subclass that makes the protected {@code toStableString()} method public
     * so it can be called from the test.
     */
    private static class TestableElementPath extends ElementPath {
        @Override
        public String toStableString() {
            return super.toStableString();
        }
    }

    @Test
    public void testToStableString() {
        TestableElementPath path = new TestableElementPath();

        // Use reflection to add elements to the path because the API for
        // building an ElementPath is not public in this test context.
        try {
            Method addElement = ElementPath.class.getDeclaredMethod("addElement", String.class);
            addElement.setAccessible(true);
            addElement.invoke(path, "root");
            addElement.invoke(path, "child");
        } catch (Exception e) {
            fail("Unable to set up ElementPath for the test: " + e);
        }

        String stable = path.toStableString();

        // Basic sanity checks
        assertNotNull("Stable string must not be null", stable);
        assertThat("Stable string should contain the first element", stable, Matchers.containsString("root"));
        assertThat("Stable string should contain the second element", stable, Matchers.containsString("child"));
        // Verify ordering – root should appear before child
        assertTrue("Root should precede child in the stable string",
                stable.indexOf("root") < stable.indexOf("child"));
    }
}
