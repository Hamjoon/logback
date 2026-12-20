package ch.qos.logback.core.pattern;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link CompositeConverter#setChildConverter(Converter)}.
 */
public class CompositeConverter_setChildConverter_3_STest {

    /**
     * A concrete subclass exposing the protected {@code childConverter} field via a getter.
     */
    private static class TestCompositeConverter extends CompositeConverter<String> {
        Converter<String> getChildConverter() {
            return this.childConverter;
        }

        @Override
        protected String transform(String event) {
            // Not used in this test.
            return event;
        }
    }

    @Test
    public void testSetChildConverter() {
        // Arrange: create the composite converter and a mock child converter.
        TestCompositeConverter composite = new TestCompositeConverter();
        @SuppressWarnings("unchecked")
        Converter<String> mockChild = (Converter<String>) Mockito.mock(Converter.class);

        // Act: set the child converter.
        composite.setChildConverter(mockChild);

        // Assert: the internal childConverter field should reference the mock we passed.
        assertSame("The child converter should be set to the provided instance",
                mockChild, composite.getChildConverter());
    }
}
