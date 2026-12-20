package ch.qos.logback.core.html;

import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HTMLLayoutBase_getCssBuilder_3_STest {

    @Test
    public void testGetCssBuilder() {
        // Create a concrete HTMLLayout (the only public concrete subclass of HTMLLayoutBase)
        HTMLLayout layout = new HTMLLayout();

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
