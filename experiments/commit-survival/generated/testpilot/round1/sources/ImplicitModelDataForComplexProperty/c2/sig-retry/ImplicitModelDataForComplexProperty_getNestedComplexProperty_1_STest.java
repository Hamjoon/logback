package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

/**
 * Tests for {@link ImplicitModelDataForComplexProperty#getNestedComplexProperty()}.
 */
public class ImplicitModelDataForComplexProperty_getNestedComplexProperty_1_STest {

    @Test
    public void testGetNestedComplexProperty() {
        // Arrange: create a dummy nested complex property
        Object dummyNested = new StringBuilder("dummy");

        // Use any valid AggregationType constant without hard‑coding its name
        AggregationType aggType = AggregationType.values()[0];

        // Act: construct the ImplicitModelDataForComplexProperty instance.
        // The PropertySetter argument is not needed for this test, so we pass null.
        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(dummyNested, null, aggType);

        // Assert: the getter must return the exact object supplied at construction
        Object result = modelData.getNestedComplexProperty();
        assertThat("Returned nested complex property should be the same instance supplied",
                result, sameInstance(dummyNested));

        // Additional sanity checks
        assertNotNull("Result should not be null", result);
        assertTrue("Result should be instance of StringBuilder", result instanceof StringBuilder);
    }
}
