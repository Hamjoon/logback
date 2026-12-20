package ch.qos.logback.core.joran.util.beans;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.beans.PropertyDescriptor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Tests for {@link BeanDescriptionFactory#create(Class)}.
 *
 * The test uses reflection to stay compatible with different
 * Logback versions where the API of {@code BeanDescriptionFactory}
 * and {@code BeanDescription} may have changed (e.g. {@code create}
 * being an instance method instead of static, or accessor methods
 * having different visibility).
 */
public class BeanDescriptionFactory_create_1_SDTest {

    /** Simple bean used for introspection tests. */
    public static class SimpleBean {
        private String foo;
        private int count;

        public String getFoo() {
            return foo;
        }

        public void setFoo(String foo) {
            this.foo = foo;
        }

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }
    }

    /** Helper to invoke a method via reflection and re‑throw checked exceptions as unchecked. */
    private static Object invoke(Object target, String methodName, Class<?>[] paramTypes, Object... args) {
        try {
            Method m = target.getClass().getMethod(methodName, paramTypes);
            return m.invoke(target, args);
        } catch (NoSuchMethodException e) {
            fail("Method '" + methodName + "' not found on class " + target.getClass().getName());
            return null; // unreachable
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }

    /** Obtain a BeanDescriptionFactory instance – works for both static‑getter and public constructor styles. */
    private static BeanDescriptionFactory obtainFactory() {
        // Try the typical static singleton accessor first
        try {
            Method getInstance = BeanDescriptionFactory.class.getMethod("getInstance");
            return (BeanDescriptionFactory) getInstance.invoke(null);
        } catch (NoSuchMethodException ignored) {
            // No static accessor – fall back to a public no‑arg constructor
            try {
                return BeanDescriptionFactory.class.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                throw new RuntimeException("Unable to obtain BeanDescriptionFactory instance", e);
            }
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new RuntimeException(e);
        }
    }

    @Test
    public void testCreate() {
        BeanDescriptionFactory factory = obtainFactory();

        // First creation – should produce a non‑null description
        BeanDescription desc1 = (BeanDescription) invoke(factory, "create",
                new Class<?>[]{Class.class}, SimpleBean.class);
        assertNotNull("BeanDescription should not be null", desc1);

        // Verify bean class (if the method exists)
        try {
            Class<?> beanClass = (Class<?>) invoke(desc1, "getBeanClass", new Class<?>[0]);
            assertEquals("Bean class should be SimpleBean", SimpleBean.class, beanClass);
        } catch (AssertionError e) {
            // If the method does not exist we simply skip this check – the rest of the test still validates the factory.
            // The failure will be reported by the assertion above.
            throw e;
        }

        // Second creation – should return the cached instance
        BeanDescription desc2 = (BeanDescription) invoke(factory, "create",
                new Class<?>[]{Class.class}, SimpleBean.class);
        assertSame("Factory should cache BeanDescription instances", desc1, desc2);

        // Verify that expected property descriptors are present
        PropertyDescriptor fooPd = (PropertyDescriptor) invoke(desc1, "getPropertyDescriptor",
                new Class<?>[]{String.class}, "foo");
        assertNotNull("PropertyDescriptor for 'foo' should exist", fooPd);
        assertEquals("Getter for 'foo' should be getFoo()", "getFoo",
                fooPd.getReadMethod().getName());
        assertEquals("Setter for 'foo' should be setFoo()", "setFoo",
                fooPd.getWriteMethod().getName());

        PropertyDescriptor countPd = (PropertyDescriptor) invoke(desc1, "getPropertyDescriptor",
                new Class<?>[]{String.class}, "count");
        assertNotNull("PropertyDescriptor for 'count' should exist", countPd);
        assertEquals("Getter for 'count' should be getCount()", "getCount",
                countPd.getReadMethod().getName());
        assertEquals("Setter for 'count' should be setCount()", "setCount",
                countPd.getWriteMethod().getName());

        // Ensure the set of property names matches expectations
        String[] propNames = (String[]) invoke(desc1, "getPropertyNames", new Class<?>[0]);
        assertThat("Property names should contain 'foo' and 'count'",
                propNames, Matchers.arrayContainingInAnyOrder("foo", "count"));
    }
}
