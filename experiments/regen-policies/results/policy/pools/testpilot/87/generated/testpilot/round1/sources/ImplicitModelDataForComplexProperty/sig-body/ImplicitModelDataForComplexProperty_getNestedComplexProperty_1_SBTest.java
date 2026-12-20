package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class ImplicitModelDataForComplexProperty_getNestedComplexProperty_1_SBTest {

    @Test
    public void testGetNestedComplexProperty() {
        // Arrange: create a mock PropertySetter and a dummy nested complex property
        PropertySetter mockPropertySetter = Mockito.mock(PropertySetter.class);
        Object expectedNestedProperty = new Object();

        // Act: instantiate the class under test with the dummy nested property
        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(
                        mockPropertySetter,
                        AggregationType.AS_ELEMENT,
                        expectedNestedProperty);

        // Assert: the getter should return the same instance that was supplied to the constructor
        assertSame("The nested complex property returned by getNestedComplexProperty() should be the same object passed to the constructor",
                expectedNestedProperty,
                modelData.getNestedComplexProperty());
    }
}
