package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CompositeConverter#setChildConverter(Converter)}.
 */
public class CompositeConverter_setChildConverter_3_STest {

    /**
     * Concrete subclass exposing the protected {@code childConverter} field.
     */
    private static class TestCompositeConverter extends CompositeConverter<String> {
        @Override
        protected String convert(String event) {
            // Not relevant for this test.
            return event;
        }

        Converter<String> getChildConverter() {
            return this.childConverter;
        }
    }

    @Test
    public void testSetChildConverter() {
        // Arrange: create a concrete CompositeConverter and a mock child converter.
        TestCompositeConverter composite = new TestCompositeConverter();
        @SuppressWarnings("unchecked")
        Converter<String> mockChild = (Converter<String>) Mockito.mock(Converter.class);

        // Act: set the child converter.
        composite.setChildConverter(mockChild);

        // Assert: the internal childConverter reference is the same mock instance.
        assertSame("The child converter should be set to the mock instance",
                mockChild, composite.getChildConverter());
    }
}
