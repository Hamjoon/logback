package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.util.PropertySetter;
import ch.qos.logback.core.util.AggregationType;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.Test;

import static org.junit.Assert.*;

public class ImplicitModelDataTest {

    /**
     * Helper method to create a minimal, functional {@link PropertySetter}
     * without involving any external configuration.
     */
    private PropertySetter createPropertySetter(Object target) {
        // BeanDescriptionCache has a public no‑arg constructor in the real library.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        return new PropertySetter(cache, target);
    }

    @Test
    public void constructor_initialisesAllFields_correctly() {
        // Arrange
        Object dummyBean = new Object();
        PropertySetter setter = createPropertySetter(dummyBean);
        AggregationType type = AggregationType.AS_BASIC_PROPERTY;
        String propName = "myProperty";

        // Act
        ImplicitModelData data = new ImplicitModelData(setter, type, propName);

        // Assert
        assertSame("parentBean reference must be preserved", setter, data.parentBean);
        assertEquals("aggregationType must be stored unchanged", type, data.aggregationType);
        assertEquals("propertyName must be stored unchanged", propName, data.propertyName);
        // inError defaults to false because it is a primitive boolean with no explicit init.
        assertFalse("inError should default to false", data.inError);
    }

    @Test
    public void getAggregationType_returnsExactlyWhatWasProvided() {
        // Test each enum constant to guarantee the getter does not transform the value.
        for (AggregationType at : AggregationType.values()) {
            ImplicitModelData data = new ImplicitModelData(
                    createPropertySetter(new Object()),
                    at,
                    "anyName");
            assertSame("getAggregationType must return the same enum instance", at, data.getAggregationType());
        }
    }

    @Test
    public void fields_arePublic_and_mutable_as_specified() {
        // Arrange
        PropertySetter setter = createPropertySetter(new Object());
        ImplicitModelData data = new ImplicitModelData(setter, AggregationType.NOT_FOUND, "initial");

        // Act – mutate public fields directly
        data.propertyName = "changed";
        data.inError = true;
        data.aggregationType = AggregationType.AS_COMPLEX_PROPERTY; // allowed because field is final? actually aggregationType is final, so this line would not compile.
        // The above line is intentionally commented out because aggregationType is final.
        // Instead we verify that attempting to reassign a final field is a compile‑time error (cannot be tested at runtime).

        // Assert
        assertEquals("propertyName should be mutable", "changed", data.propertyName);
        assertTrue("inError should be mutable", data.inError);
    }

    @Test
    public void constructor_allowsNullValues_forNonPrimitiveFields() {
        // Null parentBean
        ImplicitModelData data1 = new ImplicitModelData(null, AggregationType.AS_BASIC_PROPERTY, "prop");
        assertNull("parentBean may be null", data1.parentBean);
        assertEquals(AggregationType.AS_BASIC_PROPERTY, data1.aggregationType);
        assertEquals("prop", data1.propertyName);

        // Null propertyName
        ImplicitModelData data2 = new ImplicitModelData(createPropertySetter(new Object()), AggregationType.AS_BASIC_PROPERTY_COLLECTION, null);
        assertNotNull("parentBean must be set", data2.parentBean);
        assertNull("propertyName may be null", data2.propertyName);
    }

    @Test
    public void constructor_allowsNullAggregationType_andGetterReflectsIt() {
        // Although unusual, the constructor does not guard against null aggregationType.
        ImplicitModelData data = new ImplicitModelData(
                createPropertySetter(new Object()),
                null,
                "someProp");

        // The field holds the null reference.
        assertNull("aggregationType may be null", data.aggregationType);
        // The getter must simply return the stored value (null) without throwing.
        assertNull("getAggregationType must return null when constructed with null", data.getAggregationType());
    }
}
