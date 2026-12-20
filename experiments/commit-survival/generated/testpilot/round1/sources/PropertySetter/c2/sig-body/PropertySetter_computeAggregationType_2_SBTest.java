package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link PropertySetter#computeAggregationType(String)}.
 * The test uses a custom {@link PropertySetter} subclass that overrides the
 * lookup methods so that the behaviour of {@code computeAggregationType}
 * can be exercised deterministically.
 */
public class PropertySetter_computeAggregationType_2_SBTest {

    // -------------------------------------------------------------------------
    // Helper classes
    // -------------------------------------------------------------------------

    /**
     * Simple bean that provides an adder and a setter method.
     */
    public static class DummyBean {
        public void addItem(String s) { /* no‑op */ }
        public void setItem(String s) { /* no‑op */ }
    }

    /**
     * Subclass of {@link PropertySetter} that allows us to inject the
     * {@link Method} objects that should be returned by the lookup methods
     * and to control the {@link AggregationType} returned by
     * {@code computeRawAggregationType}.
     */
    private static class TestPropertySetter extends PropertySetter {

        private final Method adderMethod;
        private final Method setterMethod;
        private final AggregationType adderAgg;
        private final AggregationType setterAgg;

        TestPropertySetter(Object target,
                           Method adderMethod,
                           AggregationType adderAgg,
                           Method setterMethod,
                           AggregationType setterAgg) {
            super(target);
            this.adderMethod = adderMethod;
            this.adderAgg = adderAgg;
            this.setterMethod = setterMethod;
            this.setterAgg = setterAgg;
        }

        @Override
        protected Method findAdderMethod(String cName) {
            // ignore the name – we return the method we were given
            return adderMethod;
        }

        @Override
        protected Method findSetterMethod(String name) {
            // ignore the name – we return the method we were given
            return setterMethod;
        }

        @Override
        protected AggregationType computeRawAggregationType(Method m) {
            if (m == null) {
                return AggregationType.NOT_FOUND;
            }
            if (m == adderMethod) {
                return adderAgg != null ? adderAgg : AggregationType.NOT_FOUND;
            }
            if (m == setterMethod) {
                return setterAgg != null ? setterAgg : AggregationType.NOT_FOUND;
            }
            return AggregationType.NOT_FOUND;
        }

        @Override
        protected void addError(String msg) {
            // suppress logging during the test
        }
    }

    // -------------------------------------------------------------------------
    // Test
    // -------------------------------------------------------------------------

    @Test
    public void testComputeAggregationType() throws Exception {
        DummyBean bean = new DummyBean();

        Method adder = DummyBean.class.getMethod("addItem", String.class);
        Method setter = DummyBean.class.getMethod("setItem", String.class);

        // 1. Adder present and its raw type is AS_BASIC_PROPERTY → expect
        //    AS_BASIC_PROPERTY_COLLECTION.
        TestPropertySetter psAdderBasic = new TestPropertySetter(
                bean,
                adder,
                AggregationType.AS_BASIC_PROPERTY,
                null,
                null);
        assertEquals(AggregationType.AS_BASIC_PROPERTY_COLLECTION,
                psAdderBasic.computeAggregationType("item"));

        // 2. Adder present but its raw type is NOT_FOUND → expect NOT_FOUND.
        TestPropertySetter psAdderNotFound = new TestPropertySetter(
                bean,
                adder,
                AggregationType.NOT_FOUND,
                null,
                null);
        assertEquals(AggregationType.NOT_FOUND,
                psAdderNotFound.computeAggregationType("item"));

        // 3. No adder, setter present and its raw type is AS_COMPLEX_PROPERTY →
        //    expect the same aggregation type to be returned.
        TestPropertySetter psSetterComplex = new TestPropertySetter(
                bean,
                null,
                null,
                setter,
                AggregationType.AS_COMPLEX_PROPERTY);
        assertEquals(AggregationType.AS_COMPLEX_PROPERTY,
                psSetterComplex.computeAggregationType("item"));
    }
}
