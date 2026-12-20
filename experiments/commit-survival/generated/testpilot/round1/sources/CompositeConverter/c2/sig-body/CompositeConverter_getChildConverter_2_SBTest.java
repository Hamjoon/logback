package ch.qos.logback.core.pattern;

import ch.qos.logback.core.pattern.CompositeConverter;
import ch.qos.logback.core.pattern.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.lang.reflect.Field;

/**
 * Tests for {@link CompositeConverter#getChildConverter()}.
 */
public class CompositeConverter_getChildConverter_2_SBTest {

    @Test
    public void testGetChildConverter() throws Exception {
        // Create a concrete instance of CompositeConverter (it is abstract)
        CompositeConverter<Object> composite = new CompositeConverter<Object>() {
            @Override
            protected String transform(Object event, String in) {
                // No transformation needed for this test
                return in;
            }
        };

        // By default the child converter should be null
        assertNull("Child converter should be null before any assignment", composite.getChildConverter());

        // Create a dummy child converter
        Converter<Object> dummyChild = new Converter<Object>() {
            @Override
            public String convert(Object event) {
                return "dummy";
            }
        };

        // Use reflection to inject the dummy child into the composite instance
        Field childField = CompositeConverter.class.getDeclaredField("childConverter");
        childField.setAccessible(true);
        childField.set(composite, dummyChild);

        // Verify that getChildConverter returns the exact instance we injected
        assertThat("getChildConverter should return the injected child converter",
                composite.getChildConverter(), Matchers.sameInstance(dummyChild));
    }
}
