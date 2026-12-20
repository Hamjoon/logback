package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescription;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory;
import org.junit.Test;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class BeanDescriptionFactoryTest {

    /**
     * Helper subclass that captures warnings emitted by {@link BeanDescriptionFactory}
     * without requiring a real {@link Context}.
     */
    static class TestableBeanDescriptionFactory extends BeanDescriptionFactory {
        private final List<String> warnings = new ArrayList<>();

        TestableBeanDescriptionFactory() {
            // pass null context – we override addWarn so the base implementation is never called
            super(null);
        }

        @Override
        public void addWarn(String msg) {
            warnings.add(msg);
        }

        public List<String> getWarnings() {
            return warnings;
        }
    }

    /* --------------------------------------------------------------
     *  Test beans used in the various test cases
     * -------------------------------------------------------------- */

    /** Simple bean with one getter, one setter and one adder. */
    public static class SimpleBean {
        private String name;
        private int value;
        private final List<String> items = new java.util.ArrayList<>();

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getValue() {
            return value;
        }

        public void setValue(int value) {
            this.value = value;
        }

        public void addItem(String item) {
            items.add(item);
        }
    }

    /** Bean containing duplicate getters (getFoo() and isFoo()). */
    public static class DuplicateGetterBean {
        private boolean foo;

        public boolean isFoo() {
            return foo;
        }

        public boolean getFoo() {
            return foo;
        }

        public void setFoo(boolean foo) {
            this.foo = foo;
        }
    }

    /** Bean containing duplicate setters. */
    public static class DuplicateSetterBean {
        private String bar;

        public void setBar(String bar) {
            this.bar = bar;
        }

        public void setBar(Integer bar) {
            // overload – still considered a duplicate for the same property name
        }

        public String getBar() {
            return bar;
        }
    }

    /** Bean containing duplicate adders. */
    public static class DuplicateAdderBean {
        private final List<String> list = new java.util.ArrayList<>();

        public void addElement(String e) {
            list.add(e);
        }

        public void addElement(Integer e) {
            // duplicate adder for the same property name "element"
        }
    }

    /** Generic bean that will cause a bridge method to be generated. */
    public static class GenericBean<T> {
        public T getValue() {
            return null;
        }

        public void setValue(T value) {
        }
    }

    public static class ConcreteBean extends GenericBean<String> {
        // inherits getValue() / setValue(T) – compiler creates bridge methods
    }

    /* --------------------------------------------------------------
     *  1. Basic functionality test
     * -------------------------------------------------------------- */
    @Test
    public void testCreateSimpleBean() {
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory();
        BeanDescription bd = factory.create(SimpleBean.class);

        // getters
        Map<String, Method> getters = bd.getPropertyNameToGetter();
        assertEquals(2, getters.size());
        assertTrue(getters.containsKey("name"));
        assertTrue(getters.containsKey("value"));
        assertEquals("getName", getters.get("name").getName());
        assertEquals("getValue", getters.get("value").getName());

        // setters
        Map<String, Method> setters = bd.getPropertyNameToSetter();
        assertEquals(2, setters.size());
        assertTrue(setters.containsKey("name"));
        assertTrue(setters.containsKey("value"));
        assertEquals("setName", setters.get("name").getName());
        assertEquals("setValue", setters.get("value").getName());

        // adders
        Map<String, Method> adders = bd.getPropertyNameToAdder();
        assertEquals(1, adders.size());
        assertTrue(adders.containsKey("item"));
        assertEquals("addItem", adders.get("item").getName());

        // no warnings expected
        assertTrue(factory.getWarnings().isEmpty());
    }

    /* --------------------------------------------------------------
     *  2. Duplicate getter handling (warning and precedence of "is")
     * -------------------------------------------------------------- */
    @Test
    public void testDuplicateGetterWarning() {
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory();
        BeanDescription bd = factory.create(DuplicateGetterBean.class);

        Map<String, Method> getters = bd.getPropertyNameToGetter();
        // Only one getter should survive – the one that starts with "is"
        assertEquals(1, getters.size());
        Method getter = getters.get("foo");
        assertNotNull(getter);
        assertEquals("isFoo", getter.getName());

        // Verify that a warning was recorded
        List<String> warnings = factory.getWarnings();
        assertEquals(1, warnings.size());
        assertTrue(warnings.get(0).contains("multiple getters"));
        assertTrue(warnings.get(0).contains("DuplicateGetterBean"));
        assertTrue(warnings.get(0).contains("foo"));
    }

    /* --------------------------------------------------------------
     *  3. Duplicate setter handling (warning)
     * -------------------------------------------------------------- */
    @Test
    public void testDuplicateSetterWarning() {
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory();
        BeanDescription bd = factory.create(DuplicateSetterBean.class);

        Map<String, Method> setters = bd.getPropertyNameToSetter();
        // The map will contain the *last* encountered setter (String then Integer)
        // In the loop, the Integer version overwrites the String version.
        assertEquals(1, setters.size());
        Method setter = setters.get("bar");
        assertNotNull(setter);
        assertEquals("setBar", setter.getName());
        // Parameter type should be Integer (the last one stored)
        assertEquals(Integer.class, setter.getParameterTypes()[0]);

        // Verify warning
        List<String> warnings = factory.getWarnings();
        assertEquals(1, warnings.size());
        assertTrue(warnings.get(0).contains("multiple setters"));
        assertTrue(warnings.get(0).contains("DuplicateSetterBean"));
        assertTrue(warnings.get(0).contains("bar"));
    }

    /* --------------------------------------------------------------
     *  4. Duplicate adder handling (warning)
     * -------------------------------------------------------------- */
    @Test
    public void testDuplicateAdderWarning() {
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory();
        BeanDescription bd = factory.create(DuplicateAdderBean.class);

        Map<String, Method> adders = bd.getPropertyNameToAdder();
        assertEquals(1, adders.size());
        Method adder = adders.get("element");
        assertNotNull(adder);
        assertEquals("addElement", adder.getName());

        // Verify warning
        List<String> warnings = factory.getWarnings();
        assertEquals(1, warnings.size());
        assertTrue(warnings.get(0).contains("multiple adders"));
        assertTrue(warnings.get(0).contains("DuplicateAdderBean"));
        assertTrue(warnings.get(0).contains("element"));
    }

    /* --------------------------------------------------------------
     *  5. Bridge methods must be ignored
     * -------------------------------------------------------------- */
    @Test
    public void testBridgeMethodIsIgnored() {
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory();
        BeanDescription bd = factory.create(ConcreteBean.class);

        // Expect exactly one getter ("value") and one setter ("value")
        Map<String, Method> getters = bd.getPropertyNameToGetter();
        Map<String, Method> setters = bd.getPropertyNameToSetter();

        assertEquals(1, getters.size());
        assertEquals(1, setters.size());

        Method getter = getters.get("value");
        Method setter = setters.get("value");
        assertNotNull(getter);
        assertNotNull(setter);
        // The returned methods must be the *declared* ones, not the bridge ones
        assertEquals(ConcreteBean.class, getter.getDeclaringClass().getSuperclass()); // declared in GenericBean
        assertEquals(ConcreteBean.class, setter.getDeclaringClass().getSuperclass());

        // No warnings should be emitted for bridge methods
        assertTrue(factory.getWarnings().isEmpty());
    }

    /* --------------------------------------------------------------
     *  6. Verify that non‑getter/setter/adder public methods are ignored
     * -------------------------------------------------------------- */
    public static class IrrelevantMethodsBean {
        public void doSomething() {
        }

        public static String staticMethod() {
            return "static";
        }

        private String getSecret() {
            return "secret";
        }
    }

    @Test
    public void testIrrelevantMethodsAreIgnored() {
        TestableBeanDescriptionFactory factory = new TestableBeanDescriptionFactory();
        BeanDescription bd = factory.create(IrrelevantMethodsBean.class);

        // No getters, setters or adders should be discovered
        assertTrue(bd.getPropertyNameToGetter().isEmpty());
        assertTrue(bd.getPropertyNameToSetter().isEmpty());
        assertTrue(bd.getPropertyNameToAdder().isEmpty());

        // No warnings either
        assertTrue(factory.getWarnings().isEmpty());
    }
}
