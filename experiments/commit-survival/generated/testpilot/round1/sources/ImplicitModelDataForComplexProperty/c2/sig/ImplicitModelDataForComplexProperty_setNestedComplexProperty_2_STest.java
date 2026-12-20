package ch.qos.logback.core.joran.action;

// Write nested types as Outer.Inner. When several outer classes declare the same simple name, qualify it with the declaring outer class.
import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.lang.reflect.Field;

/**
 * Tests for {@link ImplicitModelDataForComplexProperty#setNestedComplexProperty(Object)}.
 */
public class ImplicitModelDataForComplexProperty_setNestedComplexProperty_2_STest {

    @Test
    public void testSetNestedComplexProperty() throws Exception {
        // Arrange: mock a PropertySetter and create the model data instance
        PropertySetter mockSetter = Mockito.mock(PropertySetter.class);
        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(mockSetter, AggregationType.AS_ELEMENT);

        String nestedObject = "nestedValue";

        // Act: invoke the method under test
        modelData.setNestedComplexProperty(nestedObject);

        // Assert 1: the private field 'nestedComplexProperty' must contain the supplied object
        Field nestedField = ImplicitModelDataForComplexProperty.class
                .getDeclaredField("nestedComplexProperty");
        nestedField.setAccessible(true);
        Object storedValue = nestedField.get(modelData);
        assertSame("The nested complex property should be stored unchanged",
                nestedObject, storedValue);

        // Assert 2: the PropertySetter must have been notified via setComplexProperty(...)
        Mockito.verify(mockSetter, Mockito.times(1))
                .setComplexProperty(nestedObject);
    }
}
