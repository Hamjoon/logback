package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Unit tests for {@link ImplicitModelDataForComplexProperty}.
 *
 * The tests focus on:
 * <ul>
 *   <li>Correct construction of the object and inheritance of fields from {@link ImplicitModelData}.</li>
 *   <li>Behaviour of the getter/setter for the {@code nestedComplexProperty} field.</li>
 *   <li>That the {@code parentBean} reference supplied to the constructor is retained unchanged.</li>
 * </ul>
 */
public class ImplicitModelDataForComplexPropertyTest {

    /** Helper bean used only to give {@link PropertySetter} a real target object. */
    public static class SimpleBean {
        private String value;

        public void setValue(String value) {
            this.value = value;
        }

        public String getValue() {
            return value;
        }
    }

    /**
     * Creates a {@link PropertySetter} that can be used in the tests.
     * The {@link BeanDescriptionCache} is mocked because its internal behaviour
     * is irrelevant for the tests – we only need a non‑null instance.
     */
    private PropertySetter createPropertySetter(Object target) {
        BeanDescriptionCache cache = Mockito.mock(BeanDescriptionCache.class);
        return new PropertySetter(cache, target);
    }

    @Test
    public void constructor_initialisesInheritedFieldsCorrectly() {
        // Arrange
        SimpleBean bean = new SimpleBean();
        PropertySetter parentBean = createPropertySetter(bean);
        AggregationType aggType = AggregationType.AS_COMPLEX_PROPERTY;
        String propName = "complexProp";

        // Act
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentBean, aggType, propName);

        // Assert – inherited public fields
        assertSame("parentBean must be the same instance passed to the constructor",
                parentBean, data.parentBean);
        assertEquals("aggregationType must be stored correctly",
                aggType, data.aggregationType);
        assertEquals("propertyName must be stored correctly",
                propName, data.propertyName);
        assertFalse("inError flag should be false by default", data.inError);
    }

    @Test
    public void getAggregationType_returnsConstructorValue() {
        PropertySetter parentBean = createPropertySetter(new Object());
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentBean,
                        AggregationType.AS_BASIC_PROPERTY_COLLECTION,
                        "basicCollection");

        assertEquals(AggregationType.AS_BASIC_PROPERTY_COLLECTION,
                data.getAggregationType());
    }

    @Test
    public void nestedComplexProperty_setAndGet_workWithNonNullValue() {
        PropertySetter parentBean = createPropertySetter(new Object());
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentBean,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "someProp");

        // Use a distinct object to ensure identity is preserved
        String complexValue = "I am complex";
        data.setNestedComplexProperty(complexValue);

        assertSame("Getter must return the exact object set via setter",
                complexValue, data.getNestedComplexProperty());
    }

    @Test
    public void nestedComplexProperty_setAndGet_workWithNullValue() {
        PropertySetter parentBean = createPropertySetter(new Object());
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentBean,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "nullTest");

        data.setNestedComplexProperty(null);
        assertNull("Getter should return null after setting null", data.getNestedComplexProperty());
    }

    @Test
    public void nestedComplexProperty_canStoreDifferentObjectTypes() {
        PropertySetter parentBean = createPropertySetter(new Object());
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentBean,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "multiType");

        // First store a String
        String s = "stringValue";
        data.setNestedComplexProperty(s);
        assertEquals("Should retrieve the previously stored String", s, data.getNestedComplexProperty());

        // Then store an Integer
        Integer i = 42;
        data.setNestedComplexProperty(i);
        assertEquals("Should retrieve the previously stored Integer", i, data.getNestedComplexProperty());

        // Finally store a custom bean instance
        SimpleBean bean = new SimpleBean();
        bean.setValue("beanValue");
        data.setNestedComplexProperty(bean);
        assertSame("Should retrieve the exact bean instance stored", bean, data.getNestedComplexProperty());
    }

    @Test
    public void parentBeanReference_isTheSameObjectProvided() {
        SimpleBean bean = new SimpleBean();
        PropertySetter parentBean = createPropertySetter(bean);
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentBean,
                        AggregationType.AS_COMPLEX_PROPERTY,
                        "prop");

        // Verify that the reference stored inside the model data points to the same PropertySetter
        assertSame("parentBean reference must be identical to the one supplied", parentBean, data.parentBean);
    }
}
