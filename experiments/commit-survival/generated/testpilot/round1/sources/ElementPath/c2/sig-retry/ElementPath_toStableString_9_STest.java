package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;
import java.util.List;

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

        // Use reflection to add elements to the internal list because the
        // API for building an ElementPath is not public in this test context.
        try {
            Field elementListField = ElementPath.class.getDeclaredField("elementList");
            elementListField.setAccessible(true);
            @SuppressWarnings("unchecked")
            List<String> elementList = (List<String>) elementListField.get(path);
            elementList.add("root");
            elementList.add("child");
        } catch (Exception e) {
            fail("Unable to set up ElementPath for the test: " + e);
        }

        String stable = path.toStableString();

        // Basic sanity checks
        assertNotNull("Stable string must not be null", stable);
        assertThat("Stable string should contain the first element", stable,
                Matchers.containsString("root"));
        assertThat("Stable string should contain the second element", stable,
                Matchers.containsString("child"));
        // Verify ordering – root should appear before child
        assertTrue("Root should precede child in the stable string",
                stable.indexOf("root") < stable.indexOf("child"));
    }
}
