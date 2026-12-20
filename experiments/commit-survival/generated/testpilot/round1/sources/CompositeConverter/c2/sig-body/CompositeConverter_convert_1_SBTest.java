package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

/**
 * Tests the {@link CompositeConverter#convert(Object)} method.
 */
public class CompositeConverter_convert_1_SBTest {

    /**
     * Verifies that {@code convert} iterates over the child converter chain,
     * writes each part to the buffer and finally applies {@code transform}
     * to the concatenated string.
     */
    @Test
    public void testConvert() {
        // --- arrange ---------------------------------------------------------
        // a dummy event object
        final Object event = new Object();

        // mock child converters
        @SuppressWarnings("unchecked")
        Converter<Object> child1 = (Converter<Object>) Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> child2 = (Converter<Object>) Mockito.mock(Converter.class);

        // child1 appends "A", child2 appends "B"
        Mockito.doAnswer((Answer<Void>) invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("A");
            return null;
        }).when(child1).write(Mockito.any(StringBuilder.class), Mockito.eq(event));

        Mockito.doAnswer((Answer<Void>) invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("B");
            return null;
        }).when(child2).write(Mockito.any(StringBuilder.class), Mockito.eq(event));

        // link the chain: child1 -> child2
        child1.next = child2;          // protected field, accessible in same package
        child2.next = null;

        // concrete CompositeConverter that simply prefixes the result
        class TestCompositeConverter extends CompositeConverter<Object> {
            @Override
            protected String transform(Object event, String in) {
                return "transformed:" + in;
            }
        }

        TestCompositeConverter converter = new TestCompositeConverter();
        // set the head of the chain
        converter.childConverter = child1;   // protected field, accessible in same package

        // --- act -------------------------------------------------------------
        String result = converter.convert(event);

        // --- assert ----------------------------------------------------------
        // the buffer should contain "AB" and transform should prefix it
        assertThat(result, is("transformed:AB"));

        // verify that each child converter's write method was invoked exactly once
        Mockito.verify(child1, Mockito.times(1)).write(Mockito.any(StringBuilder.class), Mockito.eq(event));
        Mockito.verify(child2, Mockito.times(1)).write(Mockito.any(StringBuilder.class), Mockito.eq(event));
    }
}
