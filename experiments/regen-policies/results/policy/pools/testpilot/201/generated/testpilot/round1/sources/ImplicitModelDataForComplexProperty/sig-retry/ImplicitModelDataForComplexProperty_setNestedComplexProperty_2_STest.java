package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import org.mockito.Mockito;

/**
 * Tests for {@link ImplicitModelDataForComplexProperty#setNestedComplexProperty(Object)}.
 */
public class ImplicitModelDataForComplexProperty_setNestedComplexProperty_2_STest {

    @Test
    public void testSetNestedComplexProperty() throws Exception {
        // Arrange: create a mock PropertySetter and an instance of the class under test
        PropertySetter mockSetter = Mockito.mock(PropertySetter.class);
        // Use a known enum constant that exists in all supported Logback versions
        AggregationType aggType = AggregationType.AsIs;
        // The constructor now requires a property name as the third argument
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(mockSetter, aggType, "testProperty");

        // Verify initial state (nestedComplexProperty should be null)
        Field nestedField = ImplicitModelDataForComplexProperty.class
                .getDeclaredField("nestedComplexProperty");
        nestedField.setAccessible(true);
        assertNull("nestedComplexProperty should be null before setting", nestedField.get(data));

        // Act: set a nested complex property
        Object expectedNested = new Object();
        data.setNestedComplexProperty(expectedNested);

        // Assert: the field now holds the object we passed
        Object actualNested = nestedField.get(data);
        assertSame("nestedComplexProperty should be the object that was set", expectedNested, actualNested);

        // Additional sanity checks: other fields must remain unchanged
        Field setterField = ImplicitModelDataForComplexProperty.class
                .getDeclaredField("propertySetter");
        setterField.setAccessible(true);
        assertSame("propertySetter must remain the mock supplied at construction",
                mockSetter, setterField.get(data));

        Field aggField = ImplicitModelDataForComplexProperty.class
                .getDeclaredField("aggregationType");
        aggField.setAccessible(true);
        assertEquals("aggregationType must remain the value supplied at construction",
                aggType, aggField.get(data));
    }
}
