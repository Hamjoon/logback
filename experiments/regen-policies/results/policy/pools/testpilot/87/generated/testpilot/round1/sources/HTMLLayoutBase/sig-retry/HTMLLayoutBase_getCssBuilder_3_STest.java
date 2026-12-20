package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Fixed test for {@link HTMLLayoutBase#getCssBuilder()}.
 *
 * The original test used {@code HTMLLayout}, which is not available in the
 * compilation scope of the kata.  To keep the test self‑contained we provide a
 * minimal concrete subclass of {@link HTMLLayoutBase} that implements the
 * abstract methods with trivial behaviour.  This allows us to exercise the
 * protected {@code getCssBuilder()} method while staying in the same package,
 * so the protected inner class {@code CssBuilder} remains accessible.
 */
public class HTMLLayoutBase_getCssBuilder_3_STest {

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase}.
     *
     * All abstract methods are implemented with no‑op behaviour – the test only
     * needs the layout to be startable and to expose {@code getCssBuilder()}.
     *
     * @param <E> the type of the logging event (unused in this test)
     */
    private static class DummyHTMLLayout<E> extends HTMLLayoutBase<E> {

        @Override
        public String getContentType() {
            return "text/html";
        }

        @Override
        public String doLayout(E event) {
            // No actual layout needed for this test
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
    public void testGetCssBuilder() {
        // Create a concrete HTMLLayout (the only public concrete subclass of HTMLLayoutBase)
        DummyHTMLLayout<Object> layout = new DummyHTMLLayout<>();

        // Minimal context setup – the layout does not really need a real context for this test
        Context mockContext = Mockito.mock(Context.class);
        layout.setContext(mockContext);
        layout.start();   // ensure the layout is started (some internal init may depend on it)

        // Invoke the protected method – accessible because the test resides in the same package
        HTMLLayoutBase.CssBuilder cssBuilder = layout.getCssBuilder();

        // Basic sanity checks
        assertNotNull("CssBuilder should not be null", cssBuilder);
        String initialCss = cssBuilder.toString();
        assertThat("Initial CSS should contain a table selector", initialCss, containsString("table"));

        // Add a custom rule and verify it appears in the generated CSS
        cssBuilder.add("p", "color", "red");
        String updatedCss = cssBuilder.toString();

        // The exact formatting of the CSS string is not part of the contract,
        // therefore we only check that the essential fragments are present.
        assertThat("Updated CSS should contain the selector we added", updatedCss, containsString("p"));
        assertThat("Updated CSS should contain the property we added", updatedCss, containsString("color"));
        assertThat("Updated CSS should contain the value we added", updatedCss, containsString("red"));
    }
}
