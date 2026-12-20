package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

/**
 * Tests for {@link ImplicitModelDataForComplexProperty#getNestedComplexProperty()}.
 */
public class ImplicitModelDataForComplexProperty_getNestedComplexProperty_1_STest {

    @Test
    public void testGetNestedComplexProperty() throws Exception {
        // -----------------------------------------------------------------
        // Arrange – create a mock PropertySetter (required by the superclass)
        // -----------------------------------------------------------------
        PropertySetter mockSetter = Mockito.mock(PropertySetter.class);
        String nestedObject = "nestedValue";

        // The constructor of ImplicitModelDataForComplexProperty requires a
        // PropertySetter, an AggregationType and a property name.
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(
                        mockSetter,
                        ImplicitModelData.AggregationType.AS_ELEMENT, // any valid enum constant
                        "someProperty");

        // The field that holds the nested complex property is declared in this class.
        // Use reflection to inject the test value because there is no public setter.
        java.lang.reflect.Field nestedField = ImplicitModelDataForComplexProperty.class
                .getDeclaredField("nestedComplexProperty");
        nestedField.setAccessible(true);
        nestedField.set(data, nestedObject);

        // -----------------------------------------------------------------
        // Act & Assert – the getter should return exactly the object we stored
        // -----------------------------------------------------------------
        assertSame(
                "The getter should return the nested complex property that was set",
                nestedObject,
                data.getNestedComplexProperty());

        // -----------------------------------------------------------------
        // Verify the null‑case as well (still a single @Test method)
        // -----------------------------------------------------------------
        ImplicitModelDataForComplexProperty dataWithNull =
                new ImplicitModelDataForComplexProperty(
                        mockSetter,
                        ImplicitModelData.AggregationType.AS_ELEMENT,
                        "someProperty");
        nestedField.set(dataWithNull, null);

        assertNull(
                "The getter should return null when the nested complex property is null",
                dataWithNull.getNestedComplexProperty());
    }
}
