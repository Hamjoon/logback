package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ImplicitModelDataForComplexProperty;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ImplicitModelDataForComplexProperty#getNestedComplexProperty()}.
 */
public class ImplicitModelDataForComplexProperty_getNestedComplexProperty_1_SBTest {

    @Test
    public void testGetNestedComplexProperty() {
        // Arrange: create a mock PropertySetter (its behaviour is irrelevant for this test)
        PropertySetter mockPropertySetter = Mockito.mock(PropertySetter.class);

        // Choose any aggregation type – the actual value does not affect the nested property handling
        AggregationType aggregationType = AggregationType.AS_COMPLEX_PROPERTY;

        // The object we expect to be returned by getNestedComplexProperty()
        String expectedNestedObject = "nestedValue";

        // Create the instance under test
        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(mockPropertySetter, aggregationType, expectedNestedObject);

        // Act: retrieve the nested complex property
        Object actualNestedObject = modelData.getNestedComplexProperty();

        // Assert: the returned object should be exactly the one supplied at construction
        assertThat(actualNestedObject, is(sameInstance(expectedNestedObject)));
        assertThat(actualNestedObject, is(instanceOf(String.class)));
        assertEquals("nestedValue", actualNestedObject);
    }
}
