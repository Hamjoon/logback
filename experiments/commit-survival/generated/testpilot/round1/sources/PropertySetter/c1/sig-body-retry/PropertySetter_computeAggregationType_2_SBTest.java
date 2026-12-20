package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import static org.junit.Assert.*;

public class PropertySetter_computeAggregationType_2_SBTest {

    // Simple bean with both an adder (basic type) and a setter.
    public static class BasicBean {
        public void addString(String s) { /* no‑op */ }
        public void setString(String s) { /* no‑op */ }
    }

    // Bean with an adder that takes a complex (non‑basic) type.
    public static class ComplexBean {
        public void addChild(Child c) { /* no‑op */ }
        public void setChild(Child c) { /* no‑op */ }
    }

    // Bean that only has a setter (basic type).
    public static class SetterOnlyBean {
        public void setValue(String v) { /* no‑op */ }
    }

    // Bean with no matching adder or setter.
    public static class NoPropBean { }

    // A dummy complex type used by ComplexBean.
    public static class Child { }

    @Test
    public void testComputeAggregationType() {
        BeanDescriptionCache cache = new BeanDescriptionCache();

        // 1. Adder exists for a basic type → should map to BASIC_PROPERTY_COLLECTION.
        PropertySetter psBasic = new PropertySetter(cache, new BasicBean());
        AggregationType typeBasicAdder = psBasic.computeAggregationType("string");
        assertEquals("Adder for basic type should yield BASIC_PROPERTY_COLLECTION",
                AggregationType.AS_BASIC_PROPERTY_COLLECTION, typeBasicAdder);

        // 2. Adder exists for a complex type → should map to COMPLEX_PROPERTY_COLLECTION.
        PropertySetter psComplex = new PropertySetter(cache, new ComplexBean());
        AggregationType typeComplexAdder = psComplex.computeAggregationType("child");
        assertEquals("Adder for complex type should yield COMPLEX_PROPERTY_COLLECTION",
                AggregationType.AS_COMPLEX_PROPERTY_COLLECTION, typeComplexAdder);

        // 3. No adder, but a setter for a basic type exists → should return BASIC_PROPERTY.
        PropertySetter psSetterOnly = new PropertySetter(cache, new SetterOnlyBean());
        AggregationType typeSetter = psSetterOnly.computeAggregationType("value");
        assertEquals("Setter for basic type should yield BASIC_PROPERTY",
                AggregationType.AS_BASIC_PROPERTY, typeSetter);

        // 4. Neither adder nor setter exists → should return NOT_FOUND.
        PropertySetter psNone = new PropertySetter(cache, new NoPropBean());
        AggregationType typeNotFound = psNone.computeAggregationType("nonexistent");
        assertEquals("Missing property should yield NOT_FOUND",
                AggregationType.NOT_FOUND, typeNotFound);
    }
}
