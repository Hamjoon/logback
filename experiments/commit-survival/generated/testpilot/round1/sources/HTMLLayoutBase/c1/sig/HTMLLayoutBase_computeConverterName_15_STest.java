package ch.qos.logback.core.html;

import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Test for {@link HTMLLayoutBase#computeConverterName(Converter)}.
 */
public class HTMLLayoutBase_computeConverterName_15_STest {

    /**
     * Simple concrete {@link Converter} implementation used for the test.
     */
    private static class DummyConverter extends Converter<Object> {
        @Override
        public String convert(Object event) {
            return null; // not used in this test
        }
    }

    /**
     * Subclass of {@link HTMLLayoutBase} that makes the protected
     * {@code computeConverterName} method visible for testing.
     */
    private static class TestHTMLLayout extends HTMLLayoutBase<Object> {
        @Override
        public String doLayout(Object event) {
            return null; // not needed for this test
        }

        public String exposeComputeConverterName(Converter<Object> c) {
            return computeConverterName(c);
        }
    }

    @Test
    public void testComputeConverterName() {
        // Arrange
        TestHTMLLayout layout = new TestHTMLLayout();
        DummyConverter converter = new DummyConverter();

        // Act
        String name = layout.exposeComputeConverterName(converter);

        // Assert – the method should return the simple class name of the converter
        assertEquals("DummyConverter", name);
    }
}
