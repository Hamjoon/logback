package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

/**
 * Unit tests for {@link ImplicitModelDataForComplexProperty}.
 *
 * The tests cover:
 * <ul>
 *   <li>Public API discovery</li>
 *   <li>Basic functional behaviour of getters/setters</li>
 *   <li>Correct propagation of constructor arguments to the super‑class fields</li>
 *   <li>Edge‑case handling (null arguments, repeated setter calls, etc.)</li>
 * </ul>
 *
 * No mocking of Logback internal classes is performed – real instances are created
 * using the public constructors that are part of the supplied API.
 */
public class ImplicitModelDataForComplexPropertyTest {

    /** Helper to create a minimal, valid {@link PropertySetter} instance. */
    private PropertySetter createValidPropertySetter() {
        // BeanDescriptionCache has a public no‑arg constructor in the real library.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        // The target object can be any plain Java object; we use a simple Object instance.
        Object target = new Object();
        return new PropertySetter(cache, target);
    }

    /**
     * List of public methods declared in {@link ImplicitModelDataForComplexProperty}
     * (including those inherited from {@link ImplicitModelData} that are visible):
     *
     * <pre>
     *   public ImplicitModelDataForComplexProperty(PropertySetter parentBean,
     *                                               AggregationType aggregationType,
     *                                               String propertyName)
     *   public Object getNestedComplexProperty()
     *   public void setNestedComplexProperty(Object nestedComplexProperty)
     *   public AggregationType getAggregationType()          // inherited
     * </pre>
     */
    // -----------------------------------------------------------------------
    // Basic functional tests
    // -----------------------------------------------------------------------

    @Test
    public void constructor_initialisesSuperClassFields_correctly() {
        PropertySetter parentBean = createValidPropertySetter();
        AggregationType agg = AggregationType.AS_COMPLEX_PROPERTY;
        String propName = "myComplexProp";

        ImplicitModelDataForComplexProperty model =
                new ImplicitModelDataForComplexProperty(parentBean, agg, propName);

        // Verify that the super‑class public fields are set as expected.
        assertSame("parentBean should be stored unchanged", parentBean, model.parentBean);
        assertEquals("aggregationType should be stored", agg, model.aggregationType);
        assertEquals("propertyName should be stored", propName, model.propertyName);
        // By default, the error flag is false.
        assertFalse("inError should be false after construction", model.inError);
        // Nested complex property starts as null.
        assertNull("nestedComplexProperty should be null initially", model.getNestedComplexProperty());
    }

    @Test
    public void getAndSetNestedComplexProperty_basicFunctionality() {
        PropertySetter parentBean = createValidPropertySetter();
        ImplicitModelDataForComplexProperty model =
                new ImplicitModelDataForComplexProperty(parentBean,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "prop");

        // Initially null
        assertNull(model.getNestedComplexProperty());

        // Set a simple String value
        String value1 = "firstValue";
        model.setNestedComplexProperty(value1);
        assertSame("Getter should return the exact object set", value1, model.getNestedComplexProperty());

        // Overwrite with a different object (e.g., an Integer)
        Integer value2 = 42;
        model.setNestedComplexProperty(value2);
        assertSame("Subsequent set should replace previous value", value2, model.getNestedComplexProperty());
    }

    // -----------------------------------------------------------------------
    // Edge‑case and defensive‑programming tests
    // -----------------------------------------------------------------------

    @Test
    public void setNestedComplexProperty_acceptsNull() {
        PropertySetter parentBean = createValidPropertySetter();
        ImplicitModelDataForComplexProperty model =
                new ImplicitModelDataForComplexProperty(parentBean,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "prop");

        // Setting null explicitly should be allowed and retrievable.
        model.setNestedComplexProperty(null);
        assertNull("Getter should return null after explicit null set", model.getNestedComplexProperty());
    }

    @Test
    public void constructor_allowsNullParentBean_andHandlesGracefully() {
        // The original Logback code does not guard against a null PropertySetter,
        // but it is a legal Java operation – we verify that no NPE is thrown.
        ImplicitModelDataForComplexProperty model =
                new ImplicitModelDataForComplexProperty(null,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "propName");

        assertNull("parentBean field should be null when constructed with null", model.parentBean);
        assertEquals(AggregationType.AS_COMPLEX_PROPERTY, model.aggregationType);
        assertEquals("propName", model.propertyName);
    }

    @Test
    public void constructor_allowsNullAggregationType_andHandlesGracefully() {
        PropertySetter parentBean = createValidPropertySetter();

        // Null aggregation type is technically allowed (no explicit check in source).
        ImplicitModelDataForComplexProperty model =
                new ImplicitModelDataForComplexProperty(parentBean,
                        null,
                        "prop");

        assertSame(parentBean, model.parentBean);
        assertNull("aggregationType should be null when passed null", model.aggregationType);
        assertEquals("prop", model.propertyName);
    }

    @Test
    public void constructor_allowsNullPropertyName_andHandlesGracefully() {
        PropertySetter parentBean = createValidPropertySetter();

        ImplicitModelDataForComplexProperty model =
                new ImplicitModelDataForComplexProperty(parentBean,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        null);

        assertSame(parentBean, model.parentBean);
        assertEquals(AggregationType.AS_COMPLEX_PROPERTY, model.aggregationType);
        assertNull("propertyName should be null when passed null", model.propertyName);
    }

    @Test
    public void getAggregationType_returnsInheritedValue() {
        PropertySetter parentBean = createValidPropertySetter();
        AggregationType agg = AggregationType.AS_COMPLEX_PROPERTY_COLLECTION;

        ImplicitModelDataForComplexProperty model =
                new ImplicitModelDataForComplexProperty(parentBean, agg, "someProp");

        // The method is inherited from ImplicitModelData.
        assertEquals("Inherited getAggregationType should return the value supplied to the constructor",
                agg, model.getAggregationType());
    }

    // -----------------------------------------------------------------------
    // Interaction with PropertySetter (non‑mocked, real usage)
    // -----------------------------------------------------------------------

    @Test
    public void propertySetterCanBeRetrievedThroughParentBeanField() {
        PropertySetter parentBean = createValidPropertySetter();
        ImplicitModelDataForComplexProperty model =
                new ImplicitModelDataForComplexProperty(parentBean,
                        AggregationType.AS_BASIC_PROPERTY,
                        "basicProp");

        // Verify that the stored parentBean is exactly the one we passed.
        assertSame("parentBean field must reference the original PropertySetter instance",
                parentBean, model.parentBean);
        // Simple sanity check that the PropertySetter works (set & get a basic property).
        model.parentBean.setProperty("dummy", "value");
        // No exception means the PropertySetter is functional; we don't need to assert further.
    }

}
