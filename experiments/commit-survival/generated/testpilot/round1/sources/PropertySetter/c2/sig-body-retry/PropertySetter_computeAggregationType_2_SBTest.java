package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link PropertySetter#computeAggregationType(String)}.
 * The test uses real beans and a small {@link PropertySetter} subclass that
 * simply exposes the protected {@code computeAggregationType} method.
 */
public class PropertySetter_computeAggregationType_2_SBTest {

    // -------------------------------------------------------------------------
    // Helper beans
    // -------------------------------------------------------------------------

    /** Bean with an adder method that takes a basic type (String). */
    public static class BeanAdderBasic {
        public void addItem(String s) { /* no‑op */ }
    }

    /** Bean with an adder method that takes a non‑basic type – should be NOT_FOUND. */
    public static class BeanAdderNotFound {
        public void addItem(NotBasic nb) { /* no‑op */ }
    }

    /** Bean with a setter method that takes a non‑basic type – should be AS_COMPLEX_PROPERTY. */
    public static class BeanSetterComplex {
        public void setItem(NotBasic nb) { /* no‑op */ }
    }

    /** Simple class that is *not* considered a basic type by Logback. */
    public static class NotBasic { }

    // -------------------------------------------------------------------------
    // Test helper
    // -------------------------------------------------------------------------

    /**
     * Subclass of {@link PropertySetter} that:
     * <ul>
     *   <li>uses a fresh {@link BeanDescriptionCache}</li>
     *   <li>exposes {@code computeAggregationType} as a public method</li>
     *   <li>suppresses error logging</li>
     * </ul>
     */
    private static class ExposedPropertySetter extends PropertySetter {

        public ExposedPropertySetter(Object target) {
            super(new BeanDescriptionCache(), target);
        }

        /** Suppress logging during the test. */
        @Override
        public void addError(String msg) {
            // no‑op
        }

        /** Public wrapper around the protected method we want to test. */
        public AggregationType computeAgg(String propertyName) {
            return super.computeAggregationType(propertyName);
        }
    }

    // -------------------------------------------------------------------------
    // Tests
    // -------------------------------------------------------------------------

    @Test
    public void adderPresentAndBasicProperty() {
        BeanAdderBasic bean = new BeanAdderBasic();
        ExposedPropertySetter ps = new ExposedPropertySetter(bean);
        assertEquals(AggregationType.AS_BASIC_PROPERTY_COLLECTION,
                ps.computeAgg("item"));
    }

    @Test
    public void adderPresentButNotFound() {
        BeanAdderNotFound bean = new BeanAdderNotFound();
        ExposedPropertySetter ps = new ExposedPropertySetter(bean);
        assertEquals(AggregationType.NOT_FOUND,
                ps.computeAgg("item"));
    }

    @Test
    public void setterPresentAndComplexProperty() {
        BeanSetterComplex bean = new BeanSetterComplex();
        ExposedPropertySetter ps = new ExposedPropertySetter(bean);
        assertEquals(AggregationType.AS_COMPLEX_PROPERTY,
                ps.computeAgg("item"));
    }
}
