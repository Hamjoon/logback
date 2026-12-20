package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitModelDataForComplexPropertyTest {

    /**
     * Helper method to create a minimal, functional {@link PropertySetter}.
     * The {@link PropertySetter} constructor requires a {@link BeanDescriptionCache}
     * and a target bean instance.  For the purpose of these tests a plain
     * {@link Object} is sufficient because we never invoke any behaviour on the
     * {@code PropertySetter} – we only need the reference to be stored inside
     * {@link ImplicitModelDataForComplexProperty}.
     */
    private PropertySetter createPropertySetter() {
        BeanDescriptionCache cache = new BeanDescriptionCache();
        Object dummyTarget = new Object();
        return new PropertySetter(cache, dummyTarget);
    }

    @Test
    public void constructorInitialisesAllInheritedFields() {
        PropertySetter parentBean = createPropertySetter();
        AggregationType aggType = AggregationType.AS_COMPLEX_PROPERTY;
        String propertyName = "myComplexProp";

        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentBean, aggType, propertyName);

        // verify that the public final fields inherited from ImplicitModelData are set correctly
        assertSame("parentBean reference must be the same as supplied", parentBean, data.parentBean);
        assertEquals("aggregationType must be stored unchanged", aggType, data.aggregationType);
        assertEquals("propertyName must be stored unchanged", propertyName, data.propertyName);

        // default values
        assertFalse("inError flag should be false by default", data.inError);
        assertNull("nestedComplexProperty should be null initially", data.getNestedComplexProperty());
    }

    @Test
    public void nestedComplexPropertyGetterAndSetterWork() {
        PropertySetter parentBean = createPropertySetter();
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentBean,
                        AggregationType.AS_COMPLEX_PROPERTY_COLLECTION,
                        "listProp");

        // initially null
        assertNull("initial nestedComplexProperty must be null", data.getNestedComplexProperty());

        // set a simple String
        String payload = "simpleString";
        data.setNestedComplexProperty(payload);
        assertSame("getter should return the exact object that was set", payload, data.getNestedComplexProperty());

        // replace with another object (e.g., an Integer)
        Integer anotherPayload = 42;
        data.setNestedComplexProperty(anotherPayload);
        assertSame("setter must replace the previous value", anotherPayload, data.getNestedComplexProperty());

        // set to null explicitly
        data.setNestedComplexProperty(null);
        assertNull("setter must allow resetting to null", data.getNestedComplexProperty());
    }

    @Test
    public void nestedComplexPropertyIsInstanceSpecific() {
        PropertySetter parentBean1 = createPropertySetter();
        PropertySetter parentBean2 = createPropertySetter();

        ImplicitModelDataForComplexProperty data1 =
                new ImplicitModelDataForComplexProperty(parentBean1,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "prop1");
        ImplicitModelDataForComplexProperty data2 =
                new ImplicitModelDataForComplexProperty(parentBean2,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "prop2");

        String value1 = "valueForFirstInstance";
        String value2 = "valueForSecondInstance";

        data1.setNestedComplexProperty(value1);
        data2.setNestedComplexProperty(value2);

        assertSame("first instance should return its own value", value1, data1.getNestedComplexProperty());
        assertSame("second instance should return its own value", value2, data2.getNestedComplexProperty());

        // ensure there is no cross‑talk
        assertNotSame("instances must not share nestedComplexProperty", data1.getNestedComplexProperty(),
                data2.getNestedComplexProperty());
    }

    @Test
    public void parentBeanReferenceIsPreservedEvenWhenModifiedExternally() {
        PropertySetter parentBean = createPropertySetter();
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentBean,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "prop");

        // modify the parent bean's internal target object (the one passed to its constructor)
        // Since we used a plain Object, we cannot really change its state, but we can replace the reference
        // in the test to prove that the ImplicitModelData instance still holds the original reference.
        Object originalTarget = parentBean.getObj();
        Object newTarget = new Object();

        // The PropertySetter does not expose a setter for its target, so we simulate an external change
        // by creating a *new* PropertySetter and checking that the old ImplicitModelData still points
        // to the original PropertySetter instance.
        PropertySetter anotherSetter = new PropertySetter(new BeanDescriptionCache(), newTarget);
        // no action needed – just ensure the original reference is unchanged
        assertSame("parentBean reference inside ImplicitModelData must stay the same", parentBean, data.parentBean);
        assertSame("the underlying target object of the stored PropertySetter must be unchanged",
                originalTarget, data.parentBean.getObj());
    }
}
