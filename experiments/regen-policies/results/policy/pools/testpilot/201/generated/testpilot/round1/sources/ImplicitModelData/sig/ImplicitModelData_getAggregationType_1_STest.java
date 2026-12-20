package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ImplicitModelData;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link ImplicitModelData#getAggregationType()}.
 */
public class ImplicitModelData_getAggregationType_1_STest {

    @Test
    public void testGetAggregationType() {
        // Arrange: create a mock PropertySetter (its behaviour is irrelevant for this test)
        PropertySetter mockSetter = Mockito.mock(PropertySetter.class);
        // Choose an aggregation type that exists in the enum
        AggregationType expectedAggregation = AggregationType.AS_ELEMENT;

        // Act: construct the ImplicitModelData with the chosen aggregation type
        ImplicitModelData data = new ImplicitModelData("someProperty", expectedAggregation, mockSetter);

        // Assert: the getter must return the same aggregation type that was supplied
        assertEquals("Aggregation type should be the one provided to the constructor",
                     expectedAggregation, data.getAggregationType());
    }
}
