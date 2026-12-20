package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.util.PropertySetter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ImplicitModelDataForComplexProperty#getNestedComplexProperty()}.
 */
public class ImplicitModelDataForComplexProperty_getNestedComplexProperty_1_STest {

    @Test
    public void testGetNestedComplexProperty() throws Exception {
        // Arrange – create a mock PropertySetter (required by the superclass) and a dummy nested object
        PropertySetter mockSetter = Mockito.mock(PropertySetter.class);
        String nestedObject = "nestedValue";

        // Create an instance using the no‑arg constructor
        ImplicitModelDataForComplexProperty data = new ImplicitModelDataForComplexProperty();

        // The field that holds the PropertySetter lives in the superclass (ImplicitModelData)
        java.lang.reflect.Field setterField = ImplicitModelDataForComplexProperty.class
                .getSuperclass()
                .getDeclaredField("propertySetter");
        setterField.setAccessible(true);
        setterField.set(data, mockSetter);

        // The field that holds the nested complex property is declared in this class
        java.lang.reflect.Field nestedField = ImplicitModelDataForComplexProperty.class
                .getDeclaredField("nestedComplexProperty");
        nestedField.setAccessible(true);
        nestedField.set(data, nestedObject);

        // Act & Assert – the getter should return exactly the object we stored
        assertSame("The getter should return the nested complex property that was set",
                nestedObject, data.getNestedComplexProperty());

        // -----------------------------------------------------------------
        // Verify the null‑case as well (still a single @Test method)
        // -----------------------------------------------------------------
        ImplicitModelDataForComplexProperty dataWithNull = new ImplicitModelDataForComplexProperty();
        setterField.set(dataWithNull, mockSetter);
        nestedField.set(dataWithNull, null);

        assertNull("The getter should return null when the nested complex property is null",
                dataWithNull.getNestedComplexProperty());
    }
}
