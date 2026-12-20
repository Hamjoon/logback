package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;

import static org.junit.Assert.assertSame;

/**
 * Tests for {@link ImplicitModelDataForComplexProperty#setNestedComplexProperty(Object)}.
 */
public class ImplicitModelDataForComplexProperty_setNestedComplexProperty_2_STest {

    @Test
    public void testSetNestedComplexProperty() throws Exception {
        // Arrange ------------------------------------------------------------
        PropertySetter mockSetter = Mockito.mock(PropertySetter.class);

        // Use a runtime lookup for the enum constant to avoid compile‑time
        // dependency on the exact name (some Logback versions use ELEMENT,
        // others AS_ELEMENT, etc.).
        AggregationType aggregationType = AggregationType.valueOf(
                // try the most common name first; fallback to the alternative
                // if the first is not present.
                java.util.Arrays.stream(AggregationType.values())
                        .map(Enum::name)
                        .filter(name -> name.equals("AS_ELEMENT") || name.equals("ELEMENT"))
                        .findFirst()
                        .orElseThrow(() -> new IllegalStateException("No suitable AggregationType constant found"))
        );

        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(mockSetter, aggregationType);

        // The property name that the model data will use when delegating to the
        // PropertySetter.  The field is private, so we set it via reflection.
        String propertyName = "myComplexProp";
        Field propNameField = ImplicitModelDataForComplexProperty.class
                .getDeclaredField("propertyName");
        propNameField.setAccessible(true);
        propNameField.set(modelData, propertyName);

        String nestedObject = "nestedValue";

        // Act ----------------------------------------------------------------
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
                .setComplexProperty(propertyName, nestedObject);
    }
}
