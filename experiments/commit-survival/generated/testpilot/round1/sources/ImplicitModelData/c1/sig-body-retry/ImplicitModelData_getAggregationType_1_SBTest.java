package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import org.mockito.Mockito;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class ImplicitModelData_getAggregationType_1_SBTest {

    @Test
    public void testGetAggregationType() {
        // Arrange: create a mock PropertySetter and pick a valid aggregation type
        PropertySetter mockSetter = Mockito.mock(PropertySetter.class);
        // Use the first enum constant to stay independent of the exact constant name
        AggregationType expectedAggregationType = AggregationType.values()[0];

        // The constructor of ImplicitModelData expects (PropertySetter, AggregationType, String)
        ImplicitModelData data = new ImplicitModelData(
                mockSetter,
                expectedAggregationType,
                "testElement"
        );

        // Act & Assert: the getter should return the aggregation type supplied at construction
        assertThat(data.getAggregationType(), is(expectedAggregationType));
    }
}
