package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ImplicitModelDataForComplexProperty#getNestedComplexProperty()}.
 */
public class ImplicitModelDataForComplexProperty_getNestedComplexProperty_1_SBTest {

    @Test
    public void testGetNestedComplexProperty() {
        // Arrange: create a mock PropertySetter (the actual behavior is irrelevant for this test)
        PropertySetter mockPropertySetter = Mockito.mock(PropertySetter.class);

        // Use a concrete AggregationType value – any value is acceptable for this test.
        // If the enum does not contain AS_ELEMENT in the version under test, replace it with any existing constant.
        AggregationType aggregationType = AggregationType.AS_ELEMENT;

        // The object we expect to be returned by getNestedComplexProperty()
        String expectedNestedProperty = "expectedValue";

        // Act: instantiate the class under test with the prepared arguments
        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(mockPropertySetter, aggregationType, expectedNestedProperty);

        // Assert: the getter must return the exact object that was supplied to the constructor
        Object actualNestedProperty = modelData.getNestedComplexProperty();
        assertSame("The nested complex property returned should be the same instance supplied to the constructor",
                expectedNestedProperty, actualNestedProperty);
        assertEquals("The nested complex property should equal the expected value",
                expectedNestedProperty, actualNestedProperty);
    }
}
