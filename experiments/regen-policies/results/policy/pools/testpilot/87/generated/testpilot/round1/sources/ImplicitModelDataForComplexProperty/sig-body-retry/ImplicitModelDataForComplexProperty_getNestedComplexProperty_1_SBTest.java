package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ImplicitModelDataForComplexProperty#getNestedComplexProperty()}.
 *
 * The original test failed because the constant {@code AggregationType.AS_ELEMENT}
 * does not exist in the version of Logback used for the kata.  The aggregation type
 * is irrelevant for this particular test – we only need to verify that the
 * {@code nestedComplexProperty} supplied to the constructor is returned unchanged
 * by the getter.  Therefore we pass {@code null} for the aggregation type.
 */
public class ImplicitModelDataForComplexProperty_getNestedComplexProperty_1_SBTest {

    @Test
    public void testGetNestedComplexProperty() {
        // Arrange: create a mock PropertySetter and a dummy nested complex property
        PropertySetter mockPropertySetter = Mockito.mock(PropertySetter.class);
        Object expectedNestedProperty = new Object();

        // Act: instantiate the class under test with the dummy nested property.
        // The aggregation type is not needed for this test, so we pass null.
        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(
                        mockPropertySetter,
                        null,                     // aggregation type – not required for this test
                        expectedNestedProperty);

        // Assert: the getter should return the same instance that was supplied to the constructor
        assertSame(
                "The nested complex property returned by getNestedComplexProperty() should be the same object passed to the constructor",
                expectedNestedProperty,
                modelData.getNestedComplexProperty()
        );
    }
}
