package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.util.PropertySetterException;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Map;

import static org.junit.Assert.*;

public class PropertySetter_addBasicProperty_7_STest {

    @Test
    public void testAddBasicProperty() throws Exception {
        // Arrange: create a dummy target object and a mocked Context
        Object dummyTarget = new Object();
        Context mockContext = Mockito.mock(Context.class);

        // PropertySetter has a public constructor (Object, Context)
        PropertySetter setter = new PropertySetter(dummyTarget, mockContext);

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
            assertThat(e.getMessage(), org.hamcrest.Matchers.containsString("null"));
        }
    }
}
