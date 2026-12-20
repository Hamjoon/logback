package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import java.lang.reflect.Field;

/**
 * Tests the {@link CompositeConverter#convert(Object)} method.
 */
public class CompositeConverter_convert_1_SBTest {

    /**
     * A concrete CompositeConverter that simply prefixes the transformed string.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {
        @Override
        protected String transform(Object event, String in) {
            // simple deterministic transformation for verification
            return "transformed:" + in;
        }

        // expose the protected childConverter field for test setup
        void setChildConverter(Converter<Object> child) {
            this.childConverter = child;
        }
    }

    @Test
    public void testConvert() {
        // --- arrange ---------------------------------------------------------
        // event that will be passed through the converter chain
        final Object event = new Object();

        // mock first child converter
        @SuppressWarnings("unchecked")
        Converter<Object> child1 = (Converter<Object>) Mockito.mock(Converter.class);
        // mock second child converter
        @SuppressWarnings("unchecked")
        Converter<Object> child2 = (Converter<Object>) Mockito.mock(Converter.class);

        // child1 should write "A" to the buffer
        Mockito.doAnswer((Answer<Void>) invocation -> {
            StringBuilder sb = (StringBuilder) invocation.getArgument(0);
            sb.append("A");
            return null;
        }).when(child1).write(Mockito.any(StringBuilder.class), Mockito.eq(event));

        // child2 should write "B" to the buffer
        Mockito.doAnswer((Answer<Void>) invocation -> {
            StringBuilder sb = (StringBuilder) invocation.getArgument(0);
            sb.append("B");
            return null;
        }).when(child2).write(Mockito.any(StringBuilder.class), Mockito.eq(event));

        // link the chain: child1 -> child2 -> null
        Mockito.doReturn(child2).when(child1).next;
        Mockito.doReturn(null).when(child2).next;

        // instantiate the concrete CompositeConverter and inject the chain
        TestCompositeConverter converter = new TestCompositeConverter();
        converter.setChildConverter(child1);

        // --- act -------------------------------------------------------------
        String result = converter.convert(event);

        // --- assert ----------------------------------------------------------
        // Expected intermediary string is "AB", transformed result is prefixed
        assertThat(result, is("transformed:AB"));

        // Verify that each child converter's write method was invoked exactly once
        Mockito.verify(child1, Mockito.times(1)).write(Mockito.any(StringBuilder.class), Mockito.eq(event));
        Mockito.verify(child2, Mockito.times(1)).write(Mockito.any(StringBuilder.class), Mockito.eq(event));
    }
}
