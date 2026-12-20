package ch.qos.logback.core.joran.action;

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
public class ImplicitModelDataForComplexProperty_getNestedComplexProperty_1_STest {

    @Test
    public void testGetNestedComplexProperty() {
        // Arrange: create a dummy nested complex property and a mock PropertySetter
        Object dummyNested = new StringBuilder("dummy");
        PropertySetter mockSetter = Mockito.mock(PropertySetter.class);
        AggregationType aggType = AggregationType.AS_ELEMENT; // any valid enum constant

        // Act: construct the ImplicitModelDataForComplexProperty instance
        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(dummyNested, mockSetter, aggType);

        // Assert: the getter must return the exact object supplied at construction
        Object result = modelData.getNestedComplexProperty();
        assertThat("Returned nested complex property should be the same instance supplied",
                result, sameInstance(dummyNested));

        // Additional sanity checks
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be instance of StringBuilder", result instanceof StringBuilder);
    }
}
