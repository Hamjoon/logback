package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.assertSame;

public class ImplicitModelDataForComplexProperty_getNestedComplexProperty_1_STest {

    @Test
    public void testGetNestedComplexProperty() {
        // Arrange: create a mock PropertySetter, a dummy nested complex property and an aggregation type
        PropertySetter mockPropertySetter = Mockito.mock(PropertySetter.class);
        String expectedNestedProperty = "nestedValue";

        // Use a valid enum constant – the current Logback version defines ELEMENT (not AS_ELEMENT)
        AggregationType aggregationType = AggregationType.ELEMENT;

        // Act: instantiate the class under test (the constructor expects the aggregation type
        // as the second argument) and retrieve the nested complex property
        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(mockPropertySetter, aggregationType, expectedNestedProperty);
        Object actualNestedProperty = modelData.getNestedComplexProperty();

        // Assert: the returned object should be the same instance that was supplied to the constructor
        assertSame("The nested complex property should be returned unchanged",
                expectedNestedProperty, actualNestedProperty);
    }
}
