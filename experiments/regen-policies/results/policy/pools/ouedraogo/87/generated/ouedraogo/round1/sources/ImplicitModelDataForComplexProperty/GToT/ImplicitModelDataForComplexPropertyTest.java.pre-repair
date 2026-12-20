package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitModelDataForComplexPropertyTest {

    /**
     * Helper method to create a dummy {@link PropertySetter} that can be used in the
     * tests.  The {@link PropertySetter} constructor only needs a {@link BeanDescriptionCache}
     * and a target object.  For the purpose of these unit tests the concrete type of the
     * target object is irrelevant – a plain {@link Object} instance is sufficient.
     */
    private PropertySetter createDummyPropertySetter() {
        BeanDescriptionCache cache = new BeanDescriptionCache();
        return new PropertySetter(cache, new Object());
    }

    /**
     * Verify that the constructor correctly forwards the arguments to the superclass
     * and that the subclass fields are initialised to their default values.
     */
    @Test
    public void testConstructorInitialisesFields() {
        PropertySetter parent = createDummyPropertySetter();
        AggregationType aggType = AggregationType.AS_COMPLEX_PROPERTY;
        String propName = "myProperty";

        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parent, aggType, propName);

        // fields inherited from ImplicitModelData are public final – we can read them directly
        assertSame("parentBean should be the same instance passed to the constructor",
                parent, data.parentBean);
        assertEquals("aggregationType should be the value passed to the constructor",
                aggType, data.aggregationType);
        assertEquals("propertyName should be the value passed to the constructor",
                propName, data.propertyName);

        // subclass‑specific field must be null after construction
        assertNull("nestedComplexProperty must be null after construction",
                data.getNestedComplexProperty());
    }

    /**
     * Basic getter / setter contract for {@code nestedComplexProperty}.
     */
    @Test
    public void testGetAndSetNestedComplexProperty() {
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(createDummyPropertySetter(),
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "prop");

        Object complexObj = new Object();
        data.setNestedComplexProperty(complexObj);

        assertSame("Getter should return the exact object set via the setter",
                complexObj, data.getNestedComplexProperty());
    }

    /**
     * Setting {@code null} is a valid operation – the getter must subsequently return {@code null}.
     */
    @Test
    public void testSetNestedComplexPropertyWithNull() {
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(createDummyPropertySetter(),
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "prop");

        // first set a non‑null value to ensure the field really changes
        data.setNestedComplexProperty(new Object());
        assertNotNull(data.getNestedComplexProperty());

        // now set null and verify
        data.setNestedComplexProperty(null);
        assertNull("After setting null the getter must return null", data.getNestedComplexProperty());
    }

    /**
     * The constructor does not perform a null‑check on {@code parentBean}.
     * This test confirms that passing {@code null} does not throw an exception
     * at construction time and that the field is indeed {@code null}.
     */
    @Test
    public void testConstructorWithNullParentBean() {
        AggregationType aggType = AggregationType.NOT_FOUND;
        String propName = "nullParent";

        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(null, aggType, propName);

        assertNull("parentBean should be null when null is passed to the constructor",
                data.parentBean);
        assertEquals("aggregationType should still be stored correctly",
                aggType, data.aggregationType);
        assertEquals("propertyName should still be stored correctly",
                propName, data.propertyName);
    }

    /**
     * Edge‑case: use an aggregation type that is not normally associated with a complex
     * property (e.g., {@code AS_BASIC_PROPERTY}).  The class itself does not enforce
     * any relationship, but the test documents that the value is stored unchanged.
     */
    @Test
    public void testConstructorWithUnexpectedAggregationType() {
        PropertySetter parent = createDummyPropertySetter();
        AggregationType unexpectedAgg = AggregationType.AS_BASIC_PROPERTY;
        String propName = "unexpectedAgg";

        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parent, unexpectedAgg, propName);

        assertEquals("The aggregation type should be stored even if it is unexpected",
                unexpectedAgg, data.aggregationType);
    }
}
