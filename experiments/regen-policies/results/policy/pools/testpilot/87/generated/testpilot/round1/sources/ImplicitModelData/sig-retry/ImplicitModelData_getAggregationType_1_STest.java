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

        // Choose an arbitrary aggregation type to verify that the getter returns it unchanged
        AggregationType expectedAggregationType = AggregationType.AS_BASIC_PROPERTY;

        // Construct the ImplicitModelData instance with the chosen aggregation type.
        // The constructor expects the arguments in the order: PropertySetter, AggregationType, model class.
        ImplicitModelData data = new ImplicitModelData(
                mockSetter,                // property setter – mocked
                expectedAggregationType,  // aggregation type under test
                String.class               // model class – any non‑null class works
        );

        // Act: retrieve the aggregation type via the getter
        AggregationType actualAggregationType = data.getAggregationType();

        // Assert: the returned value must be exactly the one supplied to the constructor
        assertNotNull("Aggregation type should not be null", actualAggregationType);
        assertEquals(
                "Aggregation type returned by getAggregationType() does not match the expected value",
                expectedAggregationType,
                actualAggregationType
        );
    }
}
