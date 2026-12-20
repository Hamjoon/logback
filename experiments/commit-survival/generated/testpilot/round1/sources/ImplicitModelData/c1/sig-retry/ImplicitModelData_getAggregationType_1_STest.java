package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ImplicitModelData;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImplicitModelData_getAggregationType_1_STest {

    @Test
    public void testGetAggregationType() {
        // Obtain two distinct aggregation type values from the enum (if possible)
        AggregationType[] allTypes = AggregationType.values();
        assertThat("AggregationType enum must contain at least one value", allTypes.length, greaterThanOrEqualTo(1));

        AggregationType first = allTypes[0];
        AggregationType second = allTypes.length > 1 ? allTypes[1] : first; // fallback to first if only one value exists

        // Create an instance using the required constructor.
        // The PropertySetter and the element name are not needed for this test, so we pass null.
        ImplicitModelData data = new ImplicitModelData(null, first, null);

        // Verify that the constructor‑provided aggregation type is returned by the getter.
        assertThat("Aggregation type should match the value supplied to the constructor",
                data.getAggregationType(), is(first));

        // Change the aggregation type and verify the getter reflects the new value.
        data.setAggregationType(second);
        assertThat("Aggregation type should reflect the value set via setAggregationType",
                data.getAggregationType(), is(second));
    }
}
