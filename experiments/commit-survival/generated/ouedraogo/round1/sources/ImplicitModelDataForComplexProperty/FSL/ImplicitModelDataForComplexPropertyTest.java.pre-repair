package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitModelDataForComplexPropertyTest {

    /**
     * Helper that creates a minimal, functional {@link PropertySetter}
     * required to instantiate {@link ImplicitModelDataForComplexProperty}.
     */
    private PropertySetter createParentBean() {
        // BeanDescriptionCache has a public no‑arg constructor in the original library.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        // The second argument is the actual bean whose properties may be set.
        Object dummyBean = new Object();
        return new PropertySetter(cache, dummyBean);
    }

    @Test
    public void constructor_initializesAllInheritedAndOwnFields() {
        PropertySetter parent = createParentBean();
        AggregationType aggType = AggregationType.AS_COMPLEX_PROPERTY;
        String propName = "myProperty";

        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parent, aggType, propName);

        // inherited public final fields
        assertSame("parentBean should be the one passed to the constructor", parent, data.parentBean);
        assertEquals("aggregationType should be stored correctly", aggType, data.aggregationType);
        assertEquals("propertyName should be stored correctly", propName, data.propertyName);
        // default flag
        assertFalse("inError flag should be false by default", data.inError);
        // own fields
        assertNull("nestedComplexProperty must be null immediately after construction", data.getNestedComplexProperty());
        // inherited method
        assertEquals("getAggregationType() must return the aggregation type supplied to the super‑constructor",
                aggType, data.getAggregationType());
    }

    @Test
    public void setNestedComplexProperty_thenGet_returnsSameInstance() {
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(createParentBean(),
                        AggregationType.AS_COMPLEX_PROPERTY, "prop");

        String complexObject = "I am a complex property";

        data.setNestedComplexProperty(complexObject);
        assertSame("Getter must return the exact object set via setter", complexObject, data.getNestedComplexProperty());
    }

    @Test
    public void setNestedComplexProperty_toNull_returnsNull() {
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(createParentBean(),
                        AggregationType.AS_COMPLEX_PROPERTY, "prop");

        data.setNestedComplexProperty(null);
        assertNull("Getter should return null after setting null", data.getNestedComplexProperty());
    }

    @Test
    public void multipleSetCalls_lastValueWins() {
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(createParentBean(),
                        AggregationType.AS_COMPLEX_PROPERTY, "prop");

        Object first = new Object();
        Object second = new Object();

        data.setNestedComplexProperty(first);
        assertSame(first, data.getNestedComplexProperty());

        data.setNestedComplexProperty(second);
        assertSame(second, data.getNestedComplexProperty());
    }

    @Test
    public void aggregationTypeEnum_behaviourIsConsistent() {
        // Verify that the enum constants are the ones expected by the library.
        // This indirectly ensures that the superclass stores the enum correctly.
        assertNotNull("AggregationType.NOT_FOUND must exist", AggregationType.NOT_FOUND);
        assertNotNull("AggregationType.AS_BASIC_PROPERTY must exist", AggregationType.AS_BASIC_PROPERTY);
        assertNotNull("AggregationType.AS_COMPLEX_PROPERTY must exist", AggregationType.AS_COMPLEX_PROPERTY);
        assertNotNull("AggregationType.AS_BASIC_PROPERTY_COLLECTION must exist", AggregationType.AS_BASIC_PROPERTY_COLLECTION);
        assertNotNull("AggregationType.AS_COMPLEX_PROPERTY_COLLECTION must exist", AggregationType.AS_COMPLEX_PROPERTY_COLLECTION);
    }
}
