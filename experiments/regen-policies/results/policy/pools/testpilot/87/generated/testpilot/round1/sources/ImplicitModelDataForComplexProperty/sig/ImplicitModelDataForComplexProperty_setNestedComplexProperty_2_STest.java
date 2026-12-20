package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import org.junit.Test;
import java.lang.reflect.Field;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class ImplicitModelDataForComplexProperty_setNestedComplexProperty_2_STest {

    @Test
    public void testSetNestedComplexProperty() throws Exception {
        // Arrange: create the object under test and a mock PropertySetter
        ImplicitModelDataForComplexProperty modelData = new ImplicitModelDataForComplexProperty();
        PropertySetter mockSetter = mock(PropertySetter.class);

        // Inject the mock into the private field 'propertySetter'
        Field setterField = ImplicitModelDataForComplexProperty.class
                .getDeclaredField("propertySetter");
        setterField.setAccessible(true);
        setterField.set(modelData, mockSetter);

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
        verify(mockSetter, times(1)).setComplexProperty(nestedObject);
    }
}
