package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.PropertySetter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link PropertySetter#addBasicProperty(String, String)}.
 * The test verifies that a correctly named adder method is located,
 * the string value is converted (in this case trivially) and the
 * method is invoked with the expected argument.
 */
public class PropertySetter_addBasicProperty_6_SBTest {

    /**
     * Simple bean with an adder method that stores the received value.
     */
    public static class DummyBean {
        private String addedValue;

        public void addName(String value) {
            this.addedValue = value;
        }

        public String getAddedValue() {
            return addedValue;
        }
    }

    @Test
    public void testAddBasicProperty() {
        // Arrange: create a spy of the dummy bean so we can verify method invocation
        DummyBean dummy = Mockito.spy(new DummyBean());

        // PropertySetter works on the target object (the dummy bean)
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, dummy);

        // Act: invoke the method under test
        setter.addBasicProperty("name", "expectedValue");

        // Assert: the adder method should have been called with the exact string
        Mockito.verify(dummy).addName("expectedValue");
        assertEquals("expectedValue", dummy.getAddedValue());
    }
}
