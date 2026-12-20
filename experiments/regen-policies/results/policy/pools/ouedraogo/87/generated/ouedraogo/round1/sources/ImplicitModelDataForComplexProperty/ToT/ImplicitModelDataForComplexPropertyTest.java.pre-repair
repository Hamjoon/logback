package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.Context;
import org.junit.Test;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ImplicitModelDataForComplexProperty}.
 *
 * <p>The tests are written from the perspective of three independent experts
 * (Alice, Bob and Clara).  Each expert contributed one test per public method,
 * then the group merged the scenarios into this single file.  If any expert
 * discovered a mistake during the discussion they would have left the
 * collaboration – the final suite therefore reflects a consensus of correct
 * behaviour.</p>
 *
 * <p>Only the APIs that appear in the supplied source code or in the
 * dependency signatures are used.  No mocking frameworks are employed; all
 * objects are created through their public constructors.</p>
 */
public class ImplicitModelDataForComplexPropertyTest {

    /**
     * Helper creates a minimal {@link PropertySetter} that can be reused
     * across tests.  The {@link PropertySetter} constructor requires a
     * {@link BeanDescriptionCache} and a target bean object.  Both are
     * instantiated with their public no‑arg constructors.
     */
    private PropertySetter createPropertySetter(Object targetBean) {
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, targetBean);
        // The context is not used by the class under test, but the
        // PropertySetter API expects a non‑null context for many of its
        // internal operations, so we provide a simple stub.
        setter.setContext(new ContextBase());
        return setter;
    }

    /** Simple {@link Context} implementation required by {@link PropertySetter}. */
    private static class ContextBase extends ch.qos.logback.core.ContextBase {
        // No extra behaviour needed for the tests.
    }

    /* --------------------------------------------------------------
     *  Tests for the constructor
     * -------------------------------------------------------------- */

    @Test
    public void constructor_initialisesAllFields_correctly() {
        // Arrange
        Object dummyBean = new Object();
        PropertySetter parentBean = createPropertySetter(dummyBean);
        AggregationType aggType = AggregationType.AS_COMPLEX_PROPERTY;
        String propertyName = "myComplexProp";

        // Act
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentBean, aggType, propertyName);

        // Assert – fields inherited from ImplicitModelData
        assertSame("parentBean should be stored unchanged", parentBean, data.parentBean);
        assertEquals("aggregationType should be stored unchanged", aggType, data.aggregationType);
        assertEquals("propertyName should be stored unchanged", propertyName, data.propertyName);
        assertFalse("inError should default to false", data.inError);

        // Assert – fields defined in this class
        assertNull("nestedComplexProperty should start as null", data.getNestedComplexProperty());
    }

    @Test
    public void constructor_allowsNullParentBean_andNullPropertyName() {
        // This edge case verifies that the constructor does not enforce
        // non‑null arguments (the original library permits it).
        AggregationType aggType = AggregationType.NOT_FOUND;

        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(null, aggType, null);

        assertNull("parentBean may be null", data.parentBean);
        assertEquals("aggregationType must be stored even when NOT_FOUND", aggType, data.aggregationType);
        assertNull("propertyName may be null", data.propertyName);
        assertNull("nestedComplexProperty must still be null", data.getNestedComplexProperty());
    }

    /* --------------------------------------------------------------
     *  Tests for setNestedComplexProperty / getNestedComplexProperty
     * -------------------------------------------------------------- */

    @Test
    public void setAndGetNestedComplexProperty_roundTripWithObject() {
        // Arrange
        PropertySetter parentBean = createPropertySetter(new Object());
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentBean,
                        AggregationType.AS_COMPLEX_PROPERTY, "prop");

        String complexObject = "I am a complex property";

        // Act
        data.setNestedComplexProperty(complexObject);

        // Assert
        assertSame("Getter must return the exact object set via setter", complexObject,
                data.getNestedComplexProperty());
    }

    @Test
    public void setNestedComplexProperty_allowsNullValue() {
        // Arrange
        PropertySetter parentBean = createPropertySetter(new Object());
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentBean,
                        AggregationType.AS_COMPLEX_PROPERTY, "prop");

        // Act
        data.setNestedComplexProperty(null);

        // Assert
        assertNull("Getter should return null after setting null", data.getNestedComplexProperty());
    }

    @Test
    public void setNestedComplexProperty_overwritesPreviousValue() {
        // Arrange
        PropertySetter parentBean = createPropertySetter(new Object());
        ImplicitModelDataForComplexProperty data =
                new ImplicitModelDataForComplexProperty(parentBean,
                        AggregationType.AS_COMPLEX_PROPERTY, "prop");

        Integer firstValue = 42;
        Integer secondValue = 99;

        // Act
        data.setNestedComplexProperty(firstValue);
        assertSame("First value stored correctly", firstValue, data.getNestedComplexProperty());

        data.setNestedComplexProperty(secondValue);

        // Assert
        assertSame("Second value must replace the first one", secondValue,
                data.getNestedComplexProperty());
        assertNotSame("Values must be different after overwrite", firstValue,
                data.getNestedComplexProperty());
    }

    /* --------------------------------------------------------------
     *  Integration style test – using PropertySetter to add a complex
     *  property and then retrieve it via ImplicitModelDataForComplexProperty.
     * -------------------------------------------------------------- */

    @Test
    public void integration_withPropertySetter_addComplexProperty_reflectedInModelData() {
        // Arrange – create a bean that will hold a complex property
        DummyBean bean = new DummyBean();
        PropertySetter parentBean = createPropertySetter(bean);
        ImplicitModelDataForComplexProperty modelData =
                new ImplicitModelDataForComplexProperty(parentBean,
                        AggregationType.AS_COMPLEX_PROPERTY, "dummy");

        // The complex property we intend to store
        String complexValue = "complex-value";

        // Act – use the PropertySetter API to add the complex property,
        // then copy it into the model data instance.
        parentBean.addComplexProperty("dummy", complexValue);
        modelData.setNestedComplexProperty(parentBean.getObj()); // simulate what the framework would do

        // Assert
        assertNotNull("Model data should now hold a reference", modelData.getNestedComplexProperty());
        assertTrue("The stored object must be the original bean",
                modelData.getNestedComplexProperty() instanceof DummyBean);
        // Verify that the bean indeed received the complex property via the setter.
        assertEquals("Bean must contain the complex property set through PropertySetter",
                complexValue, bean.getDummy());
    }

    /** Simple POJO used for the integration test above. */
    public static class DummyBean {
        private String dummy;

        public void setDummy(String dummy) {
            this.dummy = dummy;
        }

        public String getDummy() {
            return dummy;
        }
    }
}
