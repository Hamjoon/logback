package ch.qos.logback.core.html;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Unit test for {@link HTMLLayoutBase#getContentType()}.
 *
 * <p>The original test tried to instantiate {@link HTMLLayoutBase} directly,
 * but the class is abstract.  This test defines a minimal concrete subclass
 * that implements the abstract methods with harmless stubs, allowing the
 * {@code getContentType()} method to be exercised.</p>
 */
public class HTMLLayoutBase_getContentType_9_SBDTest {

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase} used only for
     * testing the {@code getContentType()} contract.
     *
     * @param <E> the type of the logging event (Object is sufficient for the test)
     */
    private static class TestHTMLLayout<E> extends HTMLLayoutBase<E> {
        @Override
        public String getHeader() {
            return "";
        }

        @Override
        public String getFooter() {
            return "";
        }

        @Override
        public String getPresentationHeader() {
            return "";
        }

        @Override
        public String getPresentationFooter() {
            return "";
        }
    }

    @Test
    public void testGetContentType() {
        // Use the concrete test subclass.
        HTMLLayoutBase<Object> layout = new TestHTMLLayout<>();

        // The contract of getContentType() is to return the MIME type for HTML output.
        String contentType = layout.getContentType();

        // Verify that the returned value matches the expected constant.
        assertEquals("text/html", contentType);

        // Additional sanity checks using Hamcrest matchers.
        assertThat(contentType, Matchers.notNullValue());
        assertThat(contentType, Matchers.equalToIgnoringCase("text/html"));
    }
}
