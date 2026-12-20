package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link CompositeConverter#setChildConverter(Converter)}.
 */
public class CompositeConverter_setChildConverter_3_STest {

    /**
     * Simple concrete subclass exposing the protected {@code childConverter}
     * field via a public accessor so that we can verify the effect of
     * {@code setChildConverter}.
     */
    private static class TestCompositeConverter extends CompositeConverter<String> {
        public Converter<String> getChild() {
            return this.childConverter;
        }

        // The abstract method from Converter must be implemented, but it is not
        // used in this test.
        @Override
        protected String transform(String event) {
            return event;
        }
    }

    @Test
    public void testSetChildConverter() {
        // Arrange: create a concrete CompositeConverter and a mock child.
        TestCompositeConverter composite = new TestCompositeConverter();
        @SuppressWarnings("unchecked")
        Converter<String> mockChild = (Converter<String>) Mockito.mock(Converter.class);

        // Act: set the child converter.
        composite.setChildConverter(mockChild);

        // Assert: the child converter is stored correctly.
        assertSame("Child converter should be the same instance that was set",
                mockChild, composite.getChild());

        // Act: set the child converter to null.
        composite.setChildConverter(null);

        // Assert: the child converter reference should now be null.
        assertNull("Child converter should be null after setting null", composite.getChild());
    }
}
