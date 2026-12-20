package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ImplicitModelDataForComplexProperty#getNestedComplexProperty()}.
 */
public class ImplicitModelDataForComplexProperty_getNestedComplexProperty_1_STest {

    @Test
    public void testGetNestedComplexProperty() {
        // Arrange: create a mock PropertySetter (its behaviour is irrelevant for this test)
        PropertySetter mockSetter = Mockito.mock(PropertySetter.class);

        // Choose an aggregation type – the actual value is not important for this test
        AggregationType aggregationType = AggregationType.AS_ELEMENT;

        // The expected nested complex property name
        String expectedNested = "nestedComplexValue";

        // Act: instantiate the class under test with the mock setter, aggregation type and the nested name
        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(mockSetter, aggregationType, expectedNested);

        // Assert: the getter should return the exact same string that was supplied to the constructor
        String actualNested = modelData.getNestedComplexProperty();
        assertThat("The nested complex property should be the same value supplied to the constructor",
                actualNested, equalTo(expectedNested));
    }
}
