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
     * Concrete subclass of {@link CompositeConverter} that exposes the protected
     * {@code childConverter} field via a public accessor.
     */
    private static class TestCompositeConverter extends CompositeConverter<String> {
        @Override
        protected String transform(String event, String in) {
            // Not relevant for this test.
            return null;
        }

        public Converter<String> getChildConverter() {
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

        // Assert: the internal childConverter reference should be the mock we supplied.
        assertSame("The child converter should be set to the mock instance",
                mockChild, composite.getChildConverter());
    }
}
