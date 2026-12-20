package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link ImplicitModelDataForComplexProperty#getNestedComplexProperty()}.
 *
 * The test creates an {@code ImplicitModelDataForComplexProperty} instance with a
 * known {@code nestedComplexProperty} value and verifies that the getter returns
 * exactly the same object reference.
 *
 * The original test failed because the enum constant {@code AggregationType.AS_ONE}
 * does not exist in the version of Logback used for this project.  The constructor
 * only stores the supplied {@code AggregationType} value; it does not depend on a
 * specific constant for the purpose of this test.  Therefore we pass {@code null}
 * for the aggregation type, which is acceptable for the getter verification.
 */
public class ImplicitModelDataForComplexProperty_getNestedComplexProperty_1_SBTest {

    @Test
    public void testGetNestedComplexProperty() {
        // Arrange: create a mock PropertySetter (the real behavior is irrelevant for this test)
        PropertySetter mockPropertySetter = Mockito.mock(PropertySetter.class);

        // The aggregation type is not relevant for this test; we can safely pass null.
        AggregationType aggregationType = null;

        // The value we expect to be returned by the getter.
        String expectedNestedProperty = "expectedNestedValue";

        // Act: construct the object under test.
        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(mockPropertySetter, aggregationType, expectedNestedProperty);

        // Retrieve the nested complex property via the method under test.
        Object actualNestedProperty = modelData.getNestedComplexProperty();

        // Assert: the returned object must be the same instance we supplied.
        assertSame("The getter should return the exact object supplied to the constructor",
                expectedNestedProperty, actualNestedProperty);
    }
}
