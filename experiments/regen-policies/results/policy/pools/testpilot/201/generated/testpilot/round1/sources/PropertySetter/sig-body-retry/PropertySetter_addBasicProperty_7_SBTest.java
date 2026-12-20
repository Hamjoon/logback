package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.ArrayList;
import java.util.List;

/**
 * Tests the {@code addBasicProperty(String, String)} method of {@link PropertySetter}.
 * The test verifies that:
 * <ul>
 *   <li>a correctly‑named adder method is invoked with the converted argument,</li>
 *   <li>null values are ignored, and</li>
 *   <li>an unknown property does not cause an exception.</li>
 * </ul>
 */
public class PropertySetter_addBasicProperty_7_SBTest {

    /** Simple bean used as the target of PropertySetter. */
    public static class MyComponent {
        private final List<String> values = new ArrayList<>();

        /** Adder method that PropertySetter should discover (name will be capitalised). */
        public void addValue(String v) {
            values.add(v);
        }

        public List<String> getValues() {
            return values;
        }
    }

    @Test
    public void testAddBasicProperty() {
        // Arrange: create a target bean and a PropertySetter for it.
        MyComponent target = new MyComponent();
        PropertySetter setter = new PropertySetter(new BeanDescriptionCache(), target);

        // Act 1: add a normal property.
        setter.addBasicProperty("value", "hello");

        // Assert 1: the adder method was called and the value stored.
        assertEquals("One element should have been added", 1, target.getValues().size());
        assertEquals("hello", target.getValues().get(0));

        // Act 2: pass a null string value – should be ignored.
        setter.addBasicProperty("value", null);

        // Assert 2: the list size remains unchanged.
        assertEquals("Null value must be ignored", 1, target.getValues().size());

        // Act 3: use a property name that has no corresponding adder.
        // This should not throw an exception; the internal error handling just logs.
        setter.addBasicProperty("unknown", "test");

        // Assert 3: still no new elements added.
        assertEquals("Unknown property must not affect the bean", 1, target.getValues().size());
    }
}
