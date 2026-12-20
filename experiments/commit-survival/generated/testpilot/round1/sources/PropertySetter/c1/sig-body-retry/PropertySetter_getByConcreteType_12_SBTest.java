package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.joran.spi.BeanDescriptionCache;
import ch.qos.logback.core.joran.util.PropertySetter;
import org.junit.Test;

import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class PropertySetter_getByConcreteType_12_SBTest {

    // -------------------------------------------------------------------------
    // Helper types used only by this test
    // -------------------------------------------------------------------------

    /** Simple concrete class – should be considered unequivocally instantiable. */
    public static class ConcreteBean {
        public ConcreteBean() { }
    }

    /** Abstract class – must NOT be considered unequivocally instantiable. */
    public static abstract class AbstractBean {
        public AbstractBean() { }
    }

    /** Interface – must NOT be considered unequivocally instantiable. */
    public interface InterfaceBean { }

    /** Dummy target that declares setter‑like methods for the above types. */
    public static class DummyTarget {
        public void setConcreteBean(ConcreteBean bean) { }
        public void setAbstractBean(AbstractBean bean) { }
        public void setInterfaceBean(InterfaceBean bean) { }
    }

    // -------------------------------------------------------------------------
    // The actual test
    // -------------------------------------------------------------------------

    @Test
    public void testGetByConcreteType() throws Exception {
        // Create a PropertySetter for a dummy target instance.
        BeanDescriptionCache cache = new BeanDescriptionCache();
        PropertySetter setter = new PropertySetter(cache, new DummyTarget());

        // -----------------------------------------------------------------
        // Positive case – concrete, non‑abstract, non‑interface type
        // -----------------------------------------------------------------
        Method concreteMethod = DummyTarget.class.getMethod("setConcreteBean", ConcreteBean.class);
        Class<?> concreteResult = setter.getByConcreteType("concreteBean", concreteMethod);
        assertEquals("Concrete type should be returned for unequivocally instantiable class",
                ConcreteBean.class, concreteResult);

        // -----------------------------------------------------------------
        // Negative case – abstract class (not unequivocally instantiable)
        // -----------------------------------------------------------------
        Method abstractMethod = DummyTarget.class.getMethod("setAbstractBean", AbstractBean.class);
        Class<?> abstractResult = setter.getByConcreteType("abstractBean", abstractMethod);
        assertNull("Abstract class must yield null", abstractResult);

        // -----------------------------------------------------------------
        // Negative case – interface (not unequivocally instantiable)
        // -----------------------------------------------------------------
        Method interfaceMethod = DummyTarget.class.getMethod("setInterfaceBean", InterfaceBean.class);
        Class<?> interfaceResult = setter.getByConcreteType("interfaceBean", interfaceMethod);
        assertNull("Interface type must yield null", interfaceResult);
    }
}
