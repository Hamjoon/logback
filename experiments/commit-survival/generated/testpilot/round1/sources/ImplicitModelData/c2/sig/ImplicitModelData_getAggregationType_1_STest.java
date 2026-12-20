package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ImplicitModelData;
import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class ImplicitModelData_getAggregationType_1_STest {

    @Test
    public void testGetAggregationType() {
        // Arrange: create a mock PropertySetter and define the expected aggregation type
        PropertySetter mockPropertySetter = Mockito.mock(PropertySetter.class);
        AggregationType expectedAggregationType = AggregationType.AS_ELEMENT;

        // Act: instantiate ImplicitModelData with the expected aggregation type
        ImplicitModelData data = new ImplicitModelData(
                "testElement",          // element name (arbitrary)
                Object.class,          // model class (arbitrary)
                expectedAggregationType,
                mockPropertySetter      // mocked PropertySetter
        );

        // Assert: getAggregationType should return the value supplied at construction
        assertThat(data.getAggregationType(), Matchers.is(expectedAggregationType));
    }
}
