package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link ImplicitModelData}.
 *
 * The tests cover:
 * <ul>
 *   <li>Correct initialization of all public fields via the constructor.</li>
 *   <li>Behaviour of {@link ImplicitModelData#getAggregationType()} for each possible {@link AggregationType} value.</li>
 *   <li>Default value of the {@code inError} flag and the ability to modify it after construction.</li>
 * </ul>
 *
 * No mocking frameworks are used; real instances of {@link PropertySetter} and
 * {@link BeanDescriptionCache} are created as required by the public API.
 */
public class ImplicitModelDataTest {

    /**
     * Helper method that creates a minimal {@link PropertySetter} instance.
     *
     * @return a non‑null {@link PropertySetter}
     */
    private PropertySetter createPropertySetter() {
        // BeanDescriptionCache has a public no‑arg constructor.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        // The target bean can be any ordinary object; we use a simple POJO.
        Object dummyBean = new Object();
        return new PropertySetter(cache, dummyBean);
    }

    @Test
    public void testConstructorInitializesFields() {
        PropertySetter setter = createPropertySetter();
        AggregationType aggType = AggregationType.AS_BASIC_PROPERTY;
        String propName = "myProperty";

        ImplicitModelData data = new ImplicitModelData(setter, aggType, propName);

        // Verify that the constructor stored the arguments correctly.
        assertSame("parentBean should be the same instance passed to the constructor",
                setter, data.parentBean);
        assertEquals("aggregationType should match the argument",
                aggType, data.aggregationType);
        assertEquals("propertyName should match the argument",
                propName, data.propertyName);

        // The error flag is not set by the constructor; default must be false.
        assertFalse("inError flag should be false after construction", data.inError);
    }

    @Test
    public void testGetAggregationTypeReturnsCorrectValueForAllEnumConstants() {
        PropertySetter setter = createPropertySetter();

        // Iterate over every possible AggregationType enum constant.
        for (AggregationType type : AggregationType.values()) {
            ImplicitModelData data = new ImplicitModelData(setter, type, "prop");
            assertSame(
                    String.format("getAggregationType() should return %s", type),
                    type,
                    data.getAggregationType()
            );
        }
    }

    @Test
    public void testInErrorFlagCanBeToggled() {
        PropertySetter setter = createPropertySetter();
        ImplicitModelData data = new ImplicitModelData(setter, AggregationType.NOT_FOUND, "prop");

        // Initially false.
        assertFalse(data.inError);

        // Manually set the flag to true and verify.
        data.inError = true;
        assertTrue("inError should be true after being set", data.inError);

        // Reset to false and verify again.
        data.inError = false;
        assertFalse("inError should be false after being cleared", data.inError);
    }

    @Test
    public void testConstructorAcceptsNullArguments() {
        // The public API does not forbid nulls, so we verify that the class
        // stores them unchanged.
        ImplicitModelData data = new ImplicitModelData(null, null, null);

        assertNull("parentBean should be null when passed as null", data.parentBean);
        assertNull("aggregationType should be null when passed as null", data.aggregationType);
        assertNull("propertyName should be null when passed as null", data.propertyName);
    }
}
