package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.parser.FormattingInfo;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class CompositeConverter_toString_4_SBTest {

    /**
     * Verifies the {@code CompositeConverter#toString()} implementation.
     * The method should:
     * <ul>
     *   <li>always start with {@code CompositeConverter<}</li>
     *   <li>include the {@code FormattingInfo} when it is non‑null</li>
     *   <li>include the child converter (prefixed with {@code children: }) when it is non‑null</li>
     *   <li>always end with {@code >}</li>
     * </ul>
     */
    @Test
    public void testToString() {
        // -----------------------------------------------------------------
        // 1. Default state – both fields are null
        // -----------------------------------------------------------------
        TestCompositeConverter converter = new TestCompositeConverter();
        String defaultStr = converter.toString();

        assertThat(defaultStr, startsWith("CompositeConverter<"));
        assertThat(defaultStr, endsWith(">"));
        // No formatting info and no children should be present
        assertThat(defaultStr, not(containsString("FormattingInfo")));
        assertThat(defaultStr, not(containsString("children:")));

        // -----------------------------------------------------------------
        // 2. Only FormattingInfo is set
        // -----------------------------------------------------------------
        FormattingInfo fmtInfo = new FormattingInfo(5, 10, true);
        converter.setFormattingInfoPublic(fmtInfo);
        String fmtStr = converter.toString();

        assertThat(fmtStr, containsString(fmtInfo.toString()));
        // Child converter is still null
        assertThat(fmtStr, not(containsString("children:")));

        // -----------------------------------------------------------------
        // 3. Both FormattingInfo and a child converter are set
        // -----------------------------------------------------------------
        Converter<Object> child = new Converter<Object>() {
            @Override
            protected String convert(Object event) {
                return "child-output";
            }

            @Override
            public String toString() {
                // make the toString deterministic for the test
                return "DummyChildConverter";
            }
        };
        converter.setChildConverterPublic(child);
        String fullStr = converter.toString();

        // Should contain both the formatting info and the child description
        assertThat(fullStr, containsString(fmtInfo.toString()));
        assertThat(fullStr, containsString("children: "));
        assertThat(fullStr, containsString(child.toString()));
    }

    /**
     * Minimal concrete subclass of {@link CompositeConverter} that exposes the
     * protected fields for test manipulation.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {
        @Override
        protected String convert(Object event) {
            // Not used in this test
            return null;
        }

        // Expose protected fields for the test
        void setFormattingInfoPublic(FormattingInfo fi) {
            this.formattingInfo = fi;
        }

        void setChildConverterPublic(Converter<Object> child) {
            this.childConverter = child;
        }
    }
}
