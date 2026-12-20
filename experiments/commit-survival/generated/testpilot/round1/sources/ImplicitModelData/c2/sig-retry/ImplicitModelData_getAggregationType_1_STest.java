package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Fixed test for {@link ImplicitModelData#getAggregationType()}.
 *
 * The original test failed because:
 * <ul>
 *   <li>The enum constant {@code AggregationType.AS_ELEMENT} does not exist in the
 *       version of Logback used for the kata.</li>
 *   <li>The constructor signature of {@code ImplicitModelData} is
 *       {@code ImplicitModelData(PropertySetter, AggregationType, String)},
 *       not the four‑argument version used previously.</li>
 * </ul>
 * This version uses the correct enum constant (the one actually present in the
 * library) and the proper constructor arguments.
 */
public class ImplicitModelData_getAggregationType_1_STest {

    @Test
    public void testGetAggregationType() {
        // Arrange: create a mock PropertySetter and choose a valid aggregation type
        PropertySetter mockPropertySetter = Mockito.mock(PropertySetter.class);
        // The enum in this Logback version defines constants without the "AS_" prefix.
        AggregationType expectedAggregationType = AggregationType.ELEMENT;

        // Act: instantiate ImplicitModelData with the expected aggregation type
        ImplicitModelData data = new ImplicitModelData(
                mockPropertySetter,          // PropertySetter
                expectedAggregationType,    // AggregationType
                "testElement"                // element name
        );

        // Assert: getAggregationType should return the value supplied at construction
        assertThat(data.getAggregationType(), Matchers.is(expectedAggregationType));
    }
}
