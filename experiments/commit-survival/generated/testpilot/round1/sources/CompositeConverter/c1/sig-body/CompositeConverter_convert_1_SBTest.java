package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.mockito.invocation.InvocationOnMock;

import java.lang.reflect.Field;

/**
 * Tests the {@link CompositeConverter#convert(Object)} method.
 */
public class CompositeConverter_convert_1_SBTest {

    /**
     * A concrete CompositeConverter that simply prefixes the intermediate string
     * with "X:" in its {@code transform} implementation.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {
        @Override
        protected String transform(Object event, String in) {
            // simple deterministic transformation for testing
            return "X:" + in;
        }
    }

    @Test
    public void testConvert() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock two child converters
        @SuppressWarnings("unchecked")
        Converter<Object> child1 = (Converter<Object>) Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> child2 = (Converter<Object>) Mockito.mock(Converter.class);

        // child1.write appends "foo"
        Mockito.doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) {
                StringBuilder sb = (StringBuilder) invocation.getArgument(0);
                sb.append("foo");
                return null;
            }
        }).when(child1).write(Mockito.any(StringBuilder.class), Mockito.any());

        // child2.write appends "bar"
        Mockito.doAnswer(new Answer<Void>() {
            @Override
            public Void answer(InvocationOnMock invocation) {
                StringBuilder sb = (StringBuilder) invocation.getArgument(0);
                sb.append("bar");
                return null;
            }
        }).when(child2).write(Mockito.any(StringBuilder.class), Mockito.any());

        // link the chain: child1.next = child2
        Field nextField = Converter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(child1, child2);
        // child2 is the tail, its next stays null (default)

        // create the CompositeConverter under test
        TestCompositeConverter composite = new TestCompositeConverter();

        // inject the child chain into the composite (protected field childConverter)
        Field childConverterField = CompositeConverter.class.getDeclaredField("childConverter");
        childConverterField.setAccessible(true);
        childConverterField.set(composite, child1);

        // ----- act -----------------------------------------------------------
        String result = composite.convert(null); // event is irrelevant for this test

        // ----- assert --------------------------------------------------------
        // Expected: transform adds "X:" prefix to concatenated output "foobar"
        assertThat(result, is("X:foobar"));

        // Verify that both child converters were invoked exactly once
        Mockito.verify(child1, Mockito.times(1)).write(Mockito.any(StringBuilder.class), Mockito.isNull());
        Mockito.verify(child2, Mockito.times(1)).write(Mockito.any(StringBuilder.class), Mockito.isNull());
    }
}
