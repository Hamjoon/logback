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
        // Arrange: create a mock PropertySetter and an ImplicitModelData instance with a known aggregation type
        PropertySetter mockSetter = Mockito.mock(PropertySetter.class);
        AggregationType expectedAggregationType = AggregationType.AS_ONE;

        ImplicitModelData data = new ImplicitModelData(
                "testElement",          // element name (arbitrary)
                Object.class,          // model class (arbitrary)
                mockSetter,            // mocked PropertySetter
                expectedAggregationType // aggregation type we want to verify
        );

        // Act & Assert: the getter should return the aggregation type supplied at construction
        assertThat(data.getAggregationType(), is(expectedAggregationType));
    }
}
