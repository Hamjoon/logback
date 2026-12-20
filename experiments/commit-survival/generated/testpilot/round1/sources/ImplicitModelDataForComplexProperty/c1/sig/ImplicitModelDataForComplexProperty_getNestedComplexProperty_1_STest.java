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
        AggregationType aggregationType = AggregationType.AS_ELEMENT;

        // Act: instantiate the class under test and retrieve the nested complex property
        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(mockPropertySetter, expectedNestedProperty, aggregationType);
        Object actualNestedProperty = modelData.getNestedComplexProperty();

        // Assert: the returned object should be the same instance that was supplied to the constructor
        assertSame("The nested complex property should be returned unchanged",
                expectedNestedProperty, actualNestedProperty);
    }
}
