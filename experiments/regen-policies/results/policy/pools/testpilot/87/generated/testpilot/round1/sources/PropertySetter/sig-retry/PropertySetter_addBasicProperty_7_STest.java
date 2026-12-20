package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import org.hamcrest.Matchers;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class PropertySetter_addBasicProperty_7_STest {

    @Test
    public void testAddBasicProperty() throws Exception {
        // Arrange: create a dummy target object and a BeanDescriptionCache instance
        Object dummyTarget = new Object();
        BeanDescriptionCache cache = new BeanDescriptionCache();

        // PropertySetter has a public constructor (Object, BeanDescriptionCache)
        PropertySetter setter = new PropertySetter(dummyTarget, cache);

        // Act: add a basic property
        String propName = "myProperty";
        String propValue = "myValue";
        setter.addBasicProperty(propName, propValue);

        // Use reflection to obtain the private basicPropertyMap field
        Field mapField = PropertySetter.class.getDeclaredField("basicPropertyMap");
        mapField.setAccessible(true);
        @SuppressWarnings("unchecked")
        Map<String, String> basicPropertyMap = (Map<String, String>) mapField.get(setter);

        // Assert: the map contains the expected entry
        assertNotNull("basicPropertyMap should have been initialised", basicPropertyMap);
        assertTrue("basicPropertyMap should contain the added property",
                basicPropertyMap.containsKey(propName));
        assertEquals("The stored value should match the supplied value",
                propValue, basicPropertyMap.get(propName));

        // Additional scenario: adding a second property with the same name should replace the old value
        String newValue = "newValue";
        setter.addBasicProperty(propName, newValue);
        assertEquals("The value should be replaced by the new one",
                newValue, basicPropertyMap.get(propName));

        // Verify that adding a null value throws a PropertySetterException
        try {
            setter.addBasicProperty("nullProp", null);
            fail("Expected PropertySetterException when adding a null value");
        } catch (PropertySetterException e) {
            // expected path
            assertThat(e.getMessage(), Matchers.containsString("null"));
        }
    }
}
