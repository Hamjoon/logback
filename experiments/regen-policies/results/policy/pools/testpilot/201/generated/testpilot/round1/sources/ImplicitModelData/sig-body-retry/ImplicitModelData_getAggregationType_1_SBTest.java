package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit test for {@link ImplicitModelData#getAggregationType()}.
 */
public class ImplicitModelData_getAggregationType_1_SBTest {

    @Test
    public void testGetAggregationType() {
        // Arrange: create a mock PropertySetter (its behavior is irrelevant for this test)
        PropertySetter mockSetter = Mockito.mock(PropertySetter.class);

        // Use a null aggregation type – the getter should simply return whatever was supplied.
        AggregationType expectedAggregation = null;

        // NOTE: the constructor of ImplicitModelData expects the arguments in the order
        // (PropertySetter, componentClassName, AggregationType) in this version of Logback.
        ImplicitModelData data = new ImplicitModelData(
                mockSetter,
                "some.component.ClassName", // component class name (arbitrary)
                expectedAggregation
        );

        // Act: retrieve the aggregation type via the getter
        AggregationType actualAggregation = data.getAggregationType();

        // Assert: the returned value must be exactly the one supplied to the constructor
        assertEquals("Aggregation type should match the value provided at construction",
                expectedAggregation, actualAggregation);
    }
}
