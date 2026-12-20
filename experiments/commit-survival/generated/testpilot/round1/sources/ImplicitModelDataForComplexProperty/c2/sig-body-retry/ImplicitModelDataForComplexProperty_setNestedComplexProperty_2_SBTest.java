package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class ImplicitModelDataForComplexProperty_setNestedComplexProperty_2_SBTest {

    @Test
    public void testSetNestedComplexProperty() throws Exception {
        // Arrange: create a mock PropertySetter and an instance of the class under test
        PropertySetter mockSetter = Mockito.mock(PropertySetter.class);

        // Use the first available enum constant to stay compatible with any version of AggregationType
        AggregationType aggregationType = AggregationType.values()[0];

        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty("someProperty", mockSetter, aggregationType);

        // Act: set a non‑null nested complex property
        Object nested = new Object();
        data.setNestedComplexProperty(nested);

        // Assert: the private field `nestedComplexProperty` now holds the same reference
        Field field = ImplicitModelDataForComplexProperty.class.getDeclaredField("nestedComplexProperty");
        field.setAccessible(true);
        Object storedValue = field.get(data);
        assertSame("The nested complex property should be stored unchanged", nested, storedValue);

        // Act: set the nested complex property to null
        data.setNestedComplexProperty(null);

        // Assert: the field is now null
        Object storedAfterNull = field.get(data);
        assertNull("The nested complex property should be null after setting null", storedAfterNull);
    }
}
