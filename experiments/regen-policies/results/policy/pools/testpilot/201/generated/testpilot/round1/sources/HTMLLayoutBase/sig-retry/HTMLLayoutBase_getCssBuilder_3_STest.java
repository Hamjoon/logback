package ch.qos.logback.core.html;

import ch.qos.logback.core.LayoutBase;
import ch.qos.logback.core.spi.Converter;
import org.junit.Test;

import java.util.Collections;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class HTMLLayoutBase_getCssBuilder_3_STest {

    /**
     * Minimal concrete implementation of {@link HTMLLayoutBase} so that we can
     * instantiate it and invoke {@code getCssBuilder()}.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {

        @Override
        public String doLayout(Object event) {
            // No actual layout needed for this test.
            return "";
        }

        /**
         * {@link HTMLLayoutBase} requires subclasses to provide a map of default
         * converters. For the purpose of this test an empty map is sufficient.
         */
        @Override
        protected Map<String, Supplier<Converter<Object>>> getDefaultConverterSupplierMap() {
            return Collections.emptyMap();
        }
    }

    @Test
    public void testGetCssBuilder() {
        TestHTMLLayout layout = new TestHTMLLayout();

        // First call – we should obtain a non‑null builder containing the default CSS.
        StringBuilder builder1 = layout.getCssBuilder();
        assertNotNull("The first CssBuilder must not be null", builder1);
        String css1 = builder1.toString();
        assertThat("Default CSS should contain a rule for the table element",
                css1, containsString("table"));

        // Second call – a fresh builder must be returned (different instance).
        StringBuilder builder2 = layout.getCssBuilder();
        assertNotSame("A new CssBuilder instance should be created on each call",
                builder1, builder2);
        String css2 = builder2.toString();
        assertThat("Second builder must also contain the default table rule",
                css2, containsString("table"));

        // Mutate the first builder and verify that the second builder is unaffected.
        builder1.append(" .custom { color:#123456; }");
        String mutatedCss1 = builder1.toString();
        assertThat("Mutated builder should contain the custom rule",
                mutatedCss1, containsString(".custom"));

        String unchangedCss2 = builder2.toString();
        assertThat("The second builder must not contain the custom rule added to the first builder",
                unchangedCss2, not(containsString(".custom")));
    }
}
