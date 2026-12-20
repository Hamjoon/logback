package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.parser.FormattingInfo;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests the {@code CompositeConverter#toString()} implementation.
 */
public class CompositeConverter_toString_4_SBTest {

    /**
     * Verifies that {@code CompositeConverter#toString()} correctly incorporates the
     * {@link FormattingInfo} and the child {@link Converter} when both are present.
     */
    @Test
    public void testToString() throws Exception {
        // ----- arrange -------------------------------------------------------
        // a concrete (anonymous) subclass because CompositeConverter is abstract
        CompositeConverter<Object> converter = new CompositeConverter<Object>() {
            @Override
            protected String transform(Object event, String in) {
                // not relevant for this test
                return null;
            }
        };

        // create a real FormattingInfo instance (default ctor is sufficient)
        FormattingInfo formattingInfo = new FormattingInfo();

        // mock a child converter and give it a deterministic toString()
        @SuppressWarnings("unchecked")
        Converter<Object> child = (Converter<Object>) Mockito.mock(Converter.class);
        Mockito.when(child.toString()).thenReturn("ChildConverterMock");

        // ----- act -----------------------------------------------------------
        // set the protected fields via reflection (the API does not expose setters)
        Field fmtField = CompositeConverter.class.getDeclaredField("formattingInfo");
        fmtField.setAccessible(true);
        fmtField.set(converter, formattingInfo);

        Field childField = CompositeConverter.class.getDeclaredField("childConverter");
        childField.setAccessible(true);
        childField.set(converter, child);

        // invoke the method under test
        String result = converter.toString();

        // ----- assert ---------------------------------------------------------
        // Expected pattern: CompositeConverter<FormattingInfo..., children: ChildConverterMock>
        assertThat(result, startsWith("CompositeConverter<"));
        assertThat(result, containsString(formattingInfo.toString()));
        assertThat(result, containsString(", children: ChildConverterMock"));
        assertThat(result, endsWith(">"));
    }
}
