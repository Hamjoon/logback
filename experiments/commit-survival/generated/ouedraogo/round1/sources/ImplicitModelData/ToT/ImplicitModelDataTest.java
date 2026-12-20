package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitModelDataTest {

    /**
     * Expert 1 – basic construction test.
     * Verifies that the constructor correctly stores the supplied arguments
     * and that the default value of {@code inError} is {@code false}.
     */
    @Test
    public void testConstructorInitialisesFields() {
        // Arrange – create the minimal objects required by PropertySetter
        BeanDescriptionCache cache = new BeanDescriptionCache();
        Object dummyBean = new Object();
        PropertySetter parentSetter = new PropertySetter(cache, dummyBean);

        // Act – create the model data instance
        ImplicitModelData data = new ImplicitModelData(
                parentSetter,
                AggregationType.AS_BASIC_PROPERTY,
                "someProperty");

        // Assert – all fields must match the supplied values
        assertSame("parentBean should be the same instance passed to constructor",
                parentSetter, data.parentBean);
        assertEquals("aggregationType should be stored unchanged",
                AggregationType.AS_BASIC_PROPERTY, data.aggregationType);
        assertEquals("propertyName should be stored unchanged",
                "someProperty", data.propertyName);
        assertFalse("inError should default to false", data.inError);
    }

    /**
     * Expert 2 – getter correctness and null‑handling test.
     * Checks that {@link ImplicitModelData#getAggregationType()} returns the
     * exact enum instance supplied to the constructor, even when the
     * constructor arguments are {@code null}.
     */
    @Test
    public void testGetAggregationTypeAndNullArguments() {
        // Arrange – allow null for aggregationType and propertyName
        BeanDescriptionCache cache = new BeanDescriptionCache();
        Object dummyBean = new Object();
        PropertySetter parentSetter = new PropertySetter(cache, dummyBean);

        // Act – create an instance with null aggregation type
        ImplicitModelData dataWithNullAgg = new ImplicitModelData(
                parentSetter,
                null,
                null);

        // Assert – getter must return null (no transformation is performed)
        assertNull("getAggregationType should return null when constructed with null",
                dataWithNullAgg.getAggregationType());

        // Also verify that the fields themselves hold the null values
        assertNull("propertyName should be null when constructed with null", dataWithNullAgg.propertyName);
        assertSame("parentBean must still be the provided instance", parentSetter, dataWithNullAgg.parentBean);
    }

    /**
     * Expert 3 – mutable flag test.
     * Ensures that the public {@code inError} flag can be toggled after
     * construction and that its state is observable.
     */
    @Test
    public void testInErrorFlagMutability() {
        // Arrange
        BeanDescriptionCache cache = new BeanDescriptionCache();
        Object dummyBean = new Object();
        PropertySetter parentSetter = new PropertySetter(cache, dummyBean);
        ImplicitModelData data = new ImplicitModelData(
                parentSetter,
                AggregationType.AS_COMPLEX_PROPERTY,
                "anotherProp");

        // Pre‑condition: flag should be false
        assertFalse("inError should initially be false", data.inError);

        // Act – set the flag to true
        data.inError = true;

        // Assert – flag reflects the new value
        assertTrue("inError should be true after being set", data.inError);

        // Act – set back to false
        data.inError = false;

        // Assert – flag reflects the reverted value
        assertFalse("inError should be false after being reset", data.inError);
    }
}
