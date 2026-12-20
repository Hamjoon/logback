package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link CompositeConverter#getChildConverter()}.
 */
public class CompositeConverter_getChildConverter_2_STest {

    /**
     * A minimal concrete implementation of {@link CompositeConverter}
     * so that we can instantiate it in the test.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {
        @Override
        protected String transform(Object event, String in) {
            // No transformation needed for this test.
            return in;
        }
        // No need to override {@code convert(Object)} – the implementation in
        // {@link CompositeConverter} is sufficient for the test.
    }

    @Test
    public void testGetChildConverter() throws Exception {
        // Create the concrete converter instance.
        TestCompositeConverter converter = new TestCompositeConverter();

        // Initially the child converter should be null.
        assertThat(converter.getChildConverter(), Matchers.nullValue());

        // Create a mock child converter.
        @SuppressWarnings("unchecked")
        Converter<Object> mockChild = (Converter<Object>) Mockito.mock(Converter.class);

        // Use reflection to inject the mock into the protected field.
        Field childField = CompositeConverter.class.getDeclaredField("childConverter");
        childField.setAccessible(true);
        childField.set(converter, mockChild);

        // Verify that getChildConverter returns the injected mock.
        assertThat(converter.getChildConverter(), Matchers.sameInstance(mockChild));
    }
}
