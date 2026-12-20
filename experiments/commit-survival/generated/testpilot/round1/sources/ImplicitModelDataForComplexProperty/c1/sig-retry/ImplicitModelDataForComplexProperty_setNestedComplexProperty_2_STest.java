package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ImplicitModelDataForComplexProperty_setNestedComplexProperty_2_STest {

    @Test
    public void testSetNestedComplexProperty() throws Exception {
        // Arrange: create a mock PropertySetter and the model data instance.
        // The third constructor argument is the property name that will be passed to
        // PropertySetter#setComplexProperty(String, Object).
        PropertySetter mockSetter = mock(PropertySetter.class);
        String propertyName = "myComplexProp";
        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(mockSetter,
                                                        AggregationType.AS_COMPLEX_PROPERTY,
                                                        propertyName);

        Object nestedObject = new Object();

        // Act: invoke the method under test.
        modelData.setNestedComplexProperty(nestedObject);

        // Assert 1: PropertySetter#setComplexProperty should have been called with the
        // supplied property name and object.
        verify(mockSetter, times(1)).setComplexProperty(propertyName, nestedObject);

        // Assert 2: the private field 'nestedComplexProperty' should now hold the supplied object.
        Field field = ImplicitModelDataForComplexProperty.class
                .getDeclaredField("nestedComplexProperty");
        field.setAccessible(true);
        Object fieldValue = field.get(modelData);
        assertSame("The nestedComplexProperty field should contain the object passed to setNestedComplexProperty",
                nestedObject, fieldValue);
    }
}
