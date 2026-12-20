package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link CompositeConverter#toString()} implementation.
 */
public class CompositeConverter_toString_4_STest {

    /**
     * A minimal concrete implementation of {@link CompositeConverter} so that we can
     * instantiate it and exercise its {@code toString()} method.
     */
    private static class TestCompositeConverter extends CompositeConverter<Object> {
        @Override
        protected String transform(Object event, String in) {
            // Simple deterministic transformation – the actual logic is irrelevant for the test.
            return "transformed:" + in;
        }

        /**
         * Expose the protected {@code setName} method of {@link CompositeConverter}
         * (inherited from {@link ch.qos.logback.core.pattern.Converter}) as public
         * so the test can assign a name.
         */
        @Override
        public void setName(String name) {
            super.setName(name);
        }
    }

    @Test
    public void testToString() {
        // Arrange: create a concrete instance and give it a name.
        TestCompositeConverter converter = new TestCompositeConverter();
        converter.setName("myConverter");

        // Act: obtain the string representation.
        String result = converter.toString();

        // Assert: the result must contain the simple class name and the converter name.
        assertNotNull("toString() must not return null", result);
        assertThat("toString() should contain the class name and the converter name",
                result,
                Matchers.allOf(
                        Matchers.containsString(TestCompositeConverter.class.getSimpleName()),
                        Matchers.containsString("myConverter")
                ));
    }
}
