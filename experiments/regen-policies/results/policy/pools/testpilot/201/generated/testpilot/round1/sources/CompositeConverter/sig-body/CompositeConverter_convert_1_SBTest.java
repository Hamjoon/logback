package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import org.mockito.InOrder;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.inOrder;

/**
 * Tests the {@link CompositeConverter#convert(Object)} method.
 */
public class CompositeConverter_convert_1_SBTest {

    @Test
    public void testConvert() throws Exception {
        // ----- arrange -------------------------------------------------------
        // mock two child converters that will write "A" and "B" respectively
        @SuppressWarnings("unchecked")
        Converter<Object> c1 = (Converter<Object>) Mockito.mock(Converter.class);
        @SuppressWarnings("unchecked")
        Converter<Object> c2 = (Converter<Object>) Mockito.mock(Converter.class);

        // c1.write appends "A"
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("A");
            return null;
        }).when(c1).write(any(StringBuilder.class), any());

        // c2.write appends "B"
        doAnswer(invocation -> {
            StringBuilder sb = invocation.getArgument(0);
            sb.append("B");
            return null;
        }).when(c2).write(any(StringBuilder.class), any());

        // link the converters: c1.next = c2
        Field nextField = Converter.class.getDeclaredField("next");
        nextField.setAccessible(true);
        nextField.set(c1, c2);

        // create a concrete CompositeConverter that simply prefixes the result
        CompositeConverter<Object> composite = new CompositeConverter<Object>() {
            @Override
            protected String transform(Object event, String in) {
                return "transformed:" + in;
            }
        };

        // inject the child converter chain into the composite instance
        Field childField = CompositeConverter.class.getDeclaredField("childConverter");
        childField.setAccessible(true);
        childField.set(composite, c1);

        Object dummyEvent = new Object();

        // ----- act -----------------------------------------------------------
        String result = composite.convert(dummyEvent);

        // ----- assert --------------------------------------------------------
        // the expected string is the transformed version of "AB"
        assertEquals("transformed:AB", result);

        // verify that each converter's write method was invoked exactly once and in order
        InOrder inOrder = inOrder(c1, c2);
        inOrder.verify(c1).write(any(StringBuilder.class), any());
        inOrder.verify(c2).write(any(StringBuilder.class), any());
    }
}
