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

        // Create a distinct object to be used as the nested complex property
        Object expectedNested = new StringBuilder("nestedComplexValue");

        // Act: instantiate the class under test with the mock setter and the nested object
        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(mockSetter, expectedNested);

        // Assert: the getter should return the exact same instance that was supplied to the constructor
        Object actualNested = modelData.getNestedComplexProperty();
        assertThat("The nested complex property should be the same instance supplied to the constructor",
                actualNested, sameInstance(expectedNested));
    }
}
