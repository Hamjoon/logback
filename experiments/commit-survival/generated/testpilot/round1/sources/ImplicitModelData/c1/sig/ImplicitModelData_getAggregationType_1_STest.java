package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.action.ImplicitModelData;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ImplicitModelData_getAggregationType_1_STest {

    @Test
    public void testGetAggregationType() {
        // Create a fresh instance – the default aggregation type should be null
        ImplicitModelData data = new ImplicitModelData();
        assertThat("Default aggregation type should be null", data.getAggregationType(), nullValue());

        // Set a known aggregation type and verify the getter returns it
        data.setAggregationType(AggregationType.AS_ELEMENT);
        assertThat("Aggregation type should be AS_ELEMENT after setting it",
                data.getAggregationType(), is(AggregationType.AS_ELEMENT));

        // Change to a different value and verify again
        data.setAggregationType(AggregationType.AS_ATTRIBUTE);
        assertThat("Aggregation type should be AS_ATTRIBUTE after resetting it",
                data.getAggregationType(), is(AggregationType.AS_ATTRIBUTE));
    }
}
