package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Collections;
import java.util.List;

/**
 * Test for {@link CompositeConverter#toString()}.
 */
public class CompositeConverter_toString_4_STest {

    /**
     * Concrete subclass that exposes the protected {@code setChildConverters}
     * method and implements the required {@code transform} method.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {

        @Override
        protected String transform(Object event, String in) {
            // No transformation needed for this test
            return "";
        }

        /** Expose the protected setter for the test. */
        public void setChildren(List<Converter<Object>> children) {
            super.setChildConverters(children);
        }
    }

    @Test
    public void testToString() {
        // Create a concrete instance of the abstract CompositeConverter
        TestCompositeConverter converter = new TestCompositeConverter();

        // Mock a child converter and attach it to the composite
        @SuppressWarnings("unchecked")
        Converter<Object> child = (Converter<Object>) Mockito.mock(Converter.class);
        List<Converter<Object>> childList = Collections.singletonList(child);
        converter.setChildren(childList);

        // Invoke toString()
        String result = converter.toString();

        // Verify that the result contains the concrete class name
        assertThat(result, Matchers.startsWith(converter.getClass().getName()));
        // Verify that the result contains the string representation of the child converter
        assertThat(result, Matchers.containsString(child.toString()));
    }
}
