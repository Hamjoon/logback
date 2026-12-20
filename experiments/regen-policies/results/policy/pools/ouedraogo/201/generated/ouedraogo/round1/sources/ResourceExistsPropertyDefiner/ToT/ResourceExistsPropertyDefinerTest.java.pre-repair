package ch.qos.logback.core.property;

import ch.qos.logback.core.util.Loader;
import ch.qos.logback.core.util.OptionHelper;
import org.junit.Test;
import static org.junit.Assert.*;

public class ResourceExistsPropertyDefinerTest {

    /**
     * A small test‑double that records the last error message passed to
     * {@link #addError(String)}.  No other behaviour of {@link
     * ch.qos.logback.core.spi.ContextAwareBase} is required for the tests.
     */
    private static class TestableResourceExistsPropertyDefiner extends ResourceExistsPropertyDefiner {
        private String lastErrorMessage = null;

        @Override
        public void addError(String msg) {
            // capture the error for assertions – do not delegate to the real implementation
            this.lastErrorMessage = msg;
        }

        public String getLastErrorMessage() {
            return lastErrorMessage;
        }
    }

    /**
     * Simple sanity check for the getter / setter pair.
     */
    @Test
    public void testGetSetResource() {
        TestableResourceExistsPropertyDefiner definer = new TestableResourceExistsPropertyDefiner();
        definer.setResource("my/resource.txt");
        assertEquals("my/resource.txt", definer.getResource());
    }

    /**
     * When the resource property is {@code null}, {@code getPropertyValue()}
     * must return {@code null} and log an error.
     */
    @Test
    public void testGetPropertyValue_nullResource() {
        TestableResourceExistsPropertyDefiner definer = new TestableResourceExistsPropertyDefiner();
        definer.setResource(null);

        assertNull("Expected null when resource is not set", definer.getPropertyValue());
        assertEquals("The \"resource\" property must be set.", definer.getLastErrorMessage());
    }

    /**
     * Empty string is treated the same as {@code null}.
     */
    @Test
    public void testGetPropertyValue_emptyResource() {
        TestableResourceExistsPropertyDefiner definer = new TestableResourceExistsPropertyDefiner();
        definer.setResource("");

        assertNull(definer.getPropertyValue());
        assertEquals("The \"resource\" property must be set.", definer.getLastErrorMessage());
    }

    /**
     * A string that consists only of whitespace is also rejected.
     */
    @Test
    public void testGetPropertyValue_allSpacesResource() {
        TestableResourceExistsPropertyDefiner definer = new TestableResourceExistsPropertyDefiner();
        definer.setResource("   \t  ");

        assertNull(definer.getPropertyValue());
        assertEquals("The \"resource\" property must be set.", definer.getLastErrorMessage());
    }

    /**
     * Positive case – a resource that is present on the class‑path.
     * <p>
     * The test resource {@code /test-resource.txt} is placed under
     * {@code src/test/resources} so that it is available via the
     * system class‑loader.
     * </p>
     */
    @Test
    public void testGetPropertyValue_resourceExists() {
        // sanity check that the test resource really is on the classpath
        URL url = Loader.getResourceBySelfClassLoader("test-resource.txt");
        assertNotNull("Test resource must be reachable via Loader.getResourceBySelfClassLoader", url);

        TestableResourceExistsPropertyDefiner definer = new TestableResourceExistsPropertyDefiner();
        definer.setResource("test-resource.txt");

        String value = definer.getPropertyValue();
        assertEquals("true", value);
        assertNull("No error should be logged when the resource exists", definer.getLastErrorMessage());
    }

    /**
     * Negative case – a resource that cannot be found.
     */
    @Test
    public void testGetPropertyValue_resourceDoesNotExist() {
        TestableResourceExistsPropertyDefiner definer = new TestableResourceExistsPropertyDefiner();
        definer.setResource("non‑existent‑resource‑xyz.txt");

        String value = definer.getPropertyValue();
        assertEquals("false", value);
        assertNull("No error should be logged when the resource simply does not exist", definer.getLastErrorMessage());
    }

    /**
     * Verify the internal conversion of a boolean to the expected string
     * representation.  The method is {@code protected static} in the
     * superclass, therefore we expose it via a subclass.
     */
    @Test
    public void testBooleanAsStr() {
        assertEquals("true", PropertyDefinerBase.booleanAsStr(true));
        assertEquals("false", PropertyDefinerBase.booleanAsStr(false));
    }

    /**
     * Ensure that a resource name containing leading / trailing spaces is
     * handled as a literal name – the lookup will fail and the result must be
     * {@code "false"}.
     */
    @Test
    public void testGetPropertyValue_resourceNameWithSpaces() {
        TestableResourceExistsPropertyDefiner definer = new TestableResourceExistsPropertyDefiner();
        definer.setResource("  test-resource.txt  "); // spaces are part of the name

        String value = definer.getPropertyValue();
        // The resource with spaces does not exist, therefore the result is false.
        assertEquals("false", value);
        assertNull(definer.getLastErrorMessage());
    }
}
