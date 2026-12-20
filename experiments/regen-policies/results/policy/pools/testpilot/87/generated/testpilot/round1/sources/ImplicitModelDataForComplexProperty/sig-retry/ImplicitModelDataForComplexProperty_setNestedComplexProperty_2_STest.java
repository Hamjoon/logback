package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ImplicitModelDataForComplexProperty_setNestedComplexProperty_2_STest {

    @Test
    public void testSetNestedComplexProperty() throws Exception {
        // Arrange: create a mock PropertySetter and the object under test
        PropertySetter mockSetter = mock(PropertySetter.class);
        // the aggregation type used for a complex property – the exact value is not
        // important for the test, we just need a valid enum constant
        AggregationType aggregationType = AggregationType.AS_COMPLEX_PROPERTY;
        String propertyName = "nestedProperty";

        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(mockSetter, aggregationType, propertyName);

        // The object we will pass to setNestedComplexProperty
        Object nestedObject = new Object();

        // Act: invoke the method under test
        modelData.setNestedComplexProperty(nestedObject);

        // Assert 1: the internal field 'nestedComplexProperty' now holds the same reference
        Field nestedField = ImplicitModelDataForComplexProperty.class
                .getDeclaredField("nestedComplexProperty");
        nestedField.setAccessible(true);
        Object storedValue = nestedField.get(modelData);
        assertSame("The nested complex property should be stored unchanged",
                nestedObject, storedValue);

        // Assert 2: the PropertySetter mock was asked to set the complex property
        verify(mockSetter, times(1)).setComplexProperty(propertyName, nestedObject);
    }
}
