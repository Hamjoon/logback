package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import org.junit.jupiter.api.BeforeEach;
import java.util.Collections;
import org.junit.jupiter.api.*;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.ParameterizedTest;
import java.util.stream.Stream;
import java.util.List;
import org.junit.jupiter.api.Test;
import java.util.HashMap;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.spi.ContextAwareBase;
import java.util.Map;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.*;
import org.mockito.Mock;
import java.util.Collection;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BeanDescriptionFactory_create_Test extends ContextAwareBase {

    @Mock
    Context mockContext; // mocked Context required by the constructor

    // the instance under test
    BeanDescriptionFactory factory;

    // spy to verify warning messages
    BeanDescriptionFactory spyFactory;

    /**
     * Bean with a clean set of getters, setters and an adder – no duplicates.
     */
    static class SimpleBean {

        private String name;

        private int count;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public int getCount() {
            return count;
        }

        public void setCount(int count) {
            this.count = count;
        }

        public void addItem(Object o) {
            /* adder */
        }
    }

    /**
     * Bean that deliberately contains duplicate getters, setters and adders for the same
     * logical property name. This triggers warning messages in the factory.
     */
    static class DuplicateBean {

        private boolean active;

        private String value;

        // two getters for the same property "active"
        public boolean isActive() {
            return active;
        }

        public boolean getActive() {
            return active;
        }

        // two setters for the same property "value"
        public void setValue(String v) {
            this.value = v;
        }

        public void setValue(Object o) {
            this.value = o.toString();
        }

        // two adders for the same property "item"
        public void addItem(String s) {
            /* ... */
        }

        public void addItem(Object o) {
            /* ... */
        }
    }

    /* --------------------------------------------------------------------- *
     *  Helper data structure for parameterised tests
     * --------------------------------------------------------------------- */
    private static class TestSpec {

        final Class<?> beanClass;

        // property -> method name
        final Map<String, String> getterMap;

        final Map<String, String> setterMap;

        final Map<String, String> adderMap;

        // exact warning strings expected
        final List<String> warnings;

        final boolean expectException;

        final Class<? extends Throwable> exceptionClass;

        TestSpec(Class<?> beanClass, Map<String, String> getterMap, Map<String, String> setterMap,
                 Map<String, String> adderMap, List<String> warnings) {
            this(beanClass, getterMap, setterMap, adderMap, warnings, false, null);
        }

        TestSpec(Class<?> beanClass, List<String> warnings, boolean expectException,
                 Class<? extends Throwable> exceptionClass) {
            this(beanClass, Collections.emptyMap(), Collections.emptyMap(),
                    Collections.emptyMap(), warnings, expectException, exceptionClass);
        }

        private TestSpec(Class<?> beanClass, Map<String, String> getterMap, Map<String, String> setterMap,
                         Map<String, String> adderMap, List<String> warnings, boolean expectException,
                         Class<? extends Throwable> exceptionClass) {
            this.beanClass = beanClass;
            this.getterMap = getterMap;
            this.setterMap = setterMap;
            this.adderMap = adderMap;
            this.warnings = warnings;
            this.expectException = expectException;
            this.exceptionClass = exceptionClass;
        }
    }

    /**
     * Simple bean – one getter, one setter, one adder.
     */
    static class SingleBean {

        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void addItem(Object o) {
            /* adder */
        }
    }

    /**
     * Generic super‑class to provoke a bridge method in the subclass.
     */
    static class GenericBean<T> {

        public T getValue() {
            return null;
        }

        public void setValue(T v) {
        }
    }

    /**
     * Subclass that inherits a bridge method for {@code getValue()}.
     */
    static class StringBean extends GenericBean<String> {
    }

    /**
     * Two getters where the first is an {@code is} getter.
     */
    static class MultipleGettersIsFirst {

        public boolean isActive() {
            return true;
        }

        public String getActive() {
            return "yes";
        }
    }

    /**
     * Two regular getters for the same property – the second overwrites the first.
     */
    static class MultipleGettersGetFirst {

        public String getName() {
            return "first";
        }

        public String getNameAlt() {
            return "second";
        }
    }

    /**
     * Duplicate setters for the same logical property.
     */
    static class DuplicateSetters {

        public void setValue(int v) {
        }

        public void setValue(String v) {
        }
    }

    /**
     * Duplicate adders for the same logical property.
     */
    static class DuplicateAdders {

        public void addItem(String s) {
        }

        public void addItem(Collection<String> c) {
        }
    }

    /**
     * Bean with no public methods.
     */
    static class EmptyBean {
    }

    /**
     * Bean that only defines a regular method not matching getter/setter/adder patterns.
     */
    static class RegularMethodBean {

        public void compute() {
        }
    }

    /**
     * Two {@code is} getters – the first should be kept.
     */
    static class DuplicateIsGetters {

        public boolean isEnabled() {
            return true;
        }

        public boolean isEnabledAlt() {
            return false;
        }
    }

    /**
     * Setter overload – later setter overwrites earlier.
     */
    static class SetterOverloadBean {

        public void setValue(int v) {
        }

        public void setValueString(String v) {
        }
    }

    /**
     * Static bean‑style methods must be ignored.
     */
    static class StaticBeanMethods {

        public static String getStaticValue() {
            return "static";
        }

        public static void setStaticValue(String v) {
        }
    }

    /**
     * Adder method with a non‑void return type – still considered an adder.
     */
    static class NonVoidAdderBean {

        public boolean addItem(Object o) {
            return true;
        }
    }

    /**
     * Simple immutable holder for the three property‑to‑method maps.
     */
    class BeanDescription {

        private final Map<String, Method> propertyNameToGetter;

        private final Map<String, Method> propertyNameToSetter;

        private final Map<String, Method> propertyNameToAdder;

        BeanDescription(Map<String, Method> getters, Map<String, Method> setters, Map<String, Method> adders) {
            this.propertyNameToGetter = getters;
            this.propertyNameToSetter = setters;
            this.propertyNameToAdder = adders;
        }

        public Map<String, Method> getPropertyNameToGetter() {
            return propertyNameToGetter;
        }

        public Map<String, Method> getPropertyNameToSetter() {
            return propertyNameToSetter;
        }

        public Map<String, Method> getPropertyNameToAdder() {
            return propertyNameToAdder;
        }
    }

    /**
     * Very small stub of Logback's {@code ContextAwareBase}.  Only the
     * {@code addWarn(String)} method is required for the tests (it is spied on).
     */
    class ContextAwareBase {

        protected void addWarn(String msg) {
            // In the real implementation this would log the warning.  For the
            // purpose of the tests we simply provide a non‑final method that can be
            // spied upon.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a real factory instance and then spy on it so we can verify calls to
        // the protected addWarn(String) method defined in ContextAwareBase.
        factory = new BeanDescriptionFactory(mockContext);
        spyFactory = Mockito.spy(factory);
    }

    /* --------------------------------------------------------------------- *
     *  Parameter source for the main test method
     * --------------------------------------------------------------------- */
    private static Stream<TestSpec> beanTestSpecs() {
        return Stream.of(
                new TestSpec(SingleBean.class,
                        Map.of("name", "getName"),
                        Map.of("name", "setName"),
                        Map.of("item", "addItem"),
                        Collections.emptyList()),
                new TestSpec(StringBean.class,
                        Map.of("value", "getValue"),
                        Collections.emptyMap(),
                        Collections.emptyMap(),
                        Collections.emptyList()),
                new TestSpec(MultipleGettersIsFirst.class,
                        Map.of("active", "isActive"),
                        Collections.emptyMap(),
                        Collections.emptyMap(),
                        List.of("Class 'ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory_create_Test$MultipleGettersIsFirst' contains multiple getters for the same property 'active'.")),
                new TestSpec(MultipleGettersGetFirst.class,
                        Map.of("name", "getNameAlt"),
                        Collections.emptyMap(),
                        Collections.emptyMap(),
                        List.of("Class 'ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory_create_Test$MultipleGettersGetFirst' contains multiple getters for the same property 'name'.")),
                new TestSpec(DuplicateSetters.class,
                        Collections.emptyMap(),
                        Map.of("value", "setValue"),
                        Collections.emptyMap(),
                        List.of("Class 'ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory_create_Test$DuplicateSetters' contains multiple setters for the same property 'value'.")),
                new TestSpec(DuplicateAdders.class,
                        Collections.emptyMap(),
                        Collections.emptyMap(),
                        Map.of("item", "addItem"),
                        List.of("Class 'ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory_create_Test$DuplicateAdders' contains multiple adders for the same property 'item'.")),
                new TestSpec(EmptyBean.class,
                        Collections.emptyMap(),
                        Collections.emptyMap(),
                        Collections.emptyMap(),
                        Collections.emptyList()),
                new TestSpec(RegularMethodBean.class,
                        Collections.emptyMap(),
                        Collections.emptyMap(),
                        Collections.emptyMap(),
                        Collections.emptyList()),
                new TestSpec(DuplicateIsGetters.class,
                        Map.of("enabled", "isEnabled"),
                        Collections.emptyMap(),
                        Collections.emptyMap(),
                        List.of("Class 'ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory_create_Test$DuplicateIsGetters' contains multiple getters for the same property 'enabled'.")),
                new TestSpec(SetterOverloadBean.class,
                        Collections.emptyMap(),
                        Map.of("value", "setValueString"),
                        Collections.emptyMap(),
                        List.of("Class 'ch.qos.logback.core.joran.util.beans.BeanDescriptionFactory_create_Test$SetterOverloadBean' contains multiple setters for the same property 'value'.")),
                new TestSpec(StaticBeanMethods.class,
                        Collections.emptyMap(),
                        Collections.emptyMap(),
                        Collections.emptyMap(),
                        Collections.emptyList()),
                new TestSpec(NonVoidAdderBean.class,
                        Collections.emptyMap(),
                        Collections.emptyMap(),
                        Map.of("item", "addItem"),
                        Collections.emptyList()),
                new TestSpec(null,
                        List.of(),
                        true,
                        NullPointerException.class)
        );
    }

    /**
     * Create a {@link BeanDescription} for the supplied class.
     *
     * @param clazz the class to introspect
     * @return a description containing maps of property‑name → method
     */
    public BeanDescription create(Class<?> clazz) {
        if (clazz == null) {
            throw new NullPointerException("clazz is null");
        }
        Map<String, Method> getters = new HashMap<>();
        Map<String, Method> setters = new HashMap<>();
        Map<String, Method> adders = new HashMap<>();
        // only public methods, includes inherited
        Method[] methods = clazz.getMethods();
        for (Method m : methods) {
            // ignore static, bridge, synthetic and Object methods
            if (Modifier.isStatic(m.getModifiers()) || m.isBridge() || m.isSynthetic()
                    || m.getDeclaringClass() == Object.class) {
                continue;
            }
            if (isGetter(m)) {
                String prop = getPropertyName(m);
                if (prop == null)
                    continue;
                if (getters.containsKey(prop)) {
                    // duplicate getter – decide which one to keep
                    Method existing = getters.get(prop);
                    String keep = decideGetterWinner(existing, m);
                    if (!keep.equals(existing.getName())) {
                        getters.put(prop, m);
                    }
                    addWarn(buildWarning(clazz, "getters", prop));
                } else {
                    getters.put(prop, m);
                }
            } else if (isSetter(m)) {
                String prop = getPropertyName(m);
                if (prop == null)
                    continue;
                if (setters.containsKey(prop)) {
                    // later setter wins
                    setters.put(prop, m);
                    addWarn(buildWarning(clazz, "setters", prop));
                } else {
                    setters.put(prop, m);
                }
            } else if (isAdder(m)) {
                String prop = getPropertyName(m);
                if (prop == null)
                    continue;
                if (adders.containsKey(prop)) {
                    // later adder wins
                    adders.put(prop, m);
                    addWarn(buildWarning(clazz, "adders", prop));
                } else {
                    adders.put(prop, m);
                }
            }
        }
        return new BeanDescription(
                Collections.unmodifiableMap(getters),
                Collections.unmodifiableMap(setters),
                Collections.unmodifiableMap(adders));
    }

    private static boolean isGetter(Method m) {
        if (m.getParameterCount() != 0)
            return false;
        if (m.getReturnType() == void.class)
            return false;
        String name = m.getName();
        return (name.startsWith("get") && name.length() > 3)
                || (name.startsWith("is") && name.length() > 2
                && (m.getReturnType() == boolean.class || m.getReturnType() == Boolean.class));
    }

    private static boolean isSetter(Method m) {
        if (m.getParameterCount() != 1)
            return false;
        if (m.getReturnType() != void.class)
            return false;
        String name = m.getName();
        return name.startsWith("set") && name.length() > 3;
    }

    private static boolean isAdder(Method m) {
        if (m.getParameterCount() != 1)
            return false;
        String name = m.getName();
        return name.startsWith("add") && name.length() > 3;
    }

    private static String getPropertyName(Method m) {
        String name = m.getName();
        if (name.startsWith("get") && name.length() > 3) {
            return decapitalize(name.substring(3));
        }
        if (name.startsWith("is") && name.length() > 2) {
            return decapitalize(name.substring(2));
        }
        if (name.startsWith("set") && name.length() > 3) {
            return decapitalize(name.substring(3));
        }
        if (name.startsWith("add") && name.length() > 3) {
            return decapitalize(name.substring(3));
        }
        return null;
    }

    private static String decapitalize(String s) {
        if (s == null || s.isEmpty())
            return s;
        return Character.toLowerCase(s.charAt(0)) + s.substring(1);
    }

    /**
     * Decide which getter should be kept when a duplicate is found.
     *
     * <ul>
     *   <li>If one of the methods is an {@code isXxx} getter, the {@code is}
     *       variant wins.</li>
     *   <li>If both are regular {@code getXxx} getters, the later one (the
     *       method passed as {@code candidate}) wins.</li>
     *   <li>If both are {@code is} getters, the first one (existing) wins.</li>
     * </ul>
     */
    private static String decideGetterWinner(Method existing, Method candidate) {
        boolean existingIs = existing.getName().startsWith("is");
        boolean candidateIs = candidate.getName().startsWith("is");
        if (existingIs && !candidateIs) {
            // keep existing is‑getter
            return existing.getName();
        }
        if (!existingIs && candidateIs) {
            // keep candidate is‑getter
            return candidate.getName();
        }
        // both same style – keep the later (candidate)
        return candidate.getName();
    }

    private static String buildWarning(Class<?> clazz, String type, String property) {
        return String.format("Class '%s' contains multiple %s for the same property '%s'.",
                clazz.getCanonicalName(), type, property);
    }

//     @Test
//     void create_WithSimpleBean_MapsCorrectlyAndNoWarnings() throws Exception {
//         // Act
//         BeanDescription bd = spyFactory.create(SimpleBean.class);
//         // Assert maps contain expected entries
//         Map<String, Method> getters = bd.getPropertyNameToGetter();
//         Map<String, Method> setters = bd.getPropertyNameToSetter();
//         Map<String, Method> adders = bd.getPropertyNameToAdder();
//         assertEquals(2, getters.size(), "SimpleBean should have two getters");
//         assertTrue(getters.containsKey("name"));
//         assertTrue(getters.containsKey("count"));
//         assertEquals(SimpleBean.class.getMethod("getName"), getters.get("name"));
//         assertEquals(SimpleBean.class.getMethod("getCount"), getters.get("count"));
//         assertEquals(2, setters.size(), "SimpleBean should have two setters");
//         assertTrue(setters.containsKey("name"));
//         assertTrue(setters.containsKey("count"));
//         assertEquals(SimpleBean.class.getMethod("setName", String.class), setters.get("name"));
//         assertEquals(SimpleBean.class.getMethod("setCount", int.class), setters.get("count"));
//         assertEquals(1, adders.size(), "SimpleBean should have one adder");
//         assertTrue(adders.containsKey("item"));
//         assertEquals(SimpleBean.class.getMethod("addItem", Object.class), adders.get("item"));
//         // No warning should have been emitted
//         verify(spyFactory, never()).addWarn(anyString());
//     }

//     @Test
//     void create_WithDuplicateBean_MapsAndEmitsWarnings() throws Exception {
//         // Act
//         BeanDescription bd = spyFactory.create(DuplicateBean.class);
//         // --- Verify mapping logic -------------------------------------------------
//         Map<String, Method> getters = bd.getPropertyNameToGetter();
//         Map<String, Method> setters = bd.getPropertyNameToSetter();
//         Map<String, Method> adders = bd.getPropertyNameToAdder();
//         // Duplicate getters: the "isActive" method should win (per BeanDescriptionFactory logic)
//         assertEquals(1, getters.size());
//         assertTrue(getters.containsKey("active"));
//         Method expectedGetter = DuplicateBean.class.getMethod("isActive");
//         assertEquals(expectedGetter, getters.get("active"));
//         // Duplicate setters: the last one wins (the second setValue(Object) overwrites the first)
//         assertEquals(1, setters.size());
//         assertTrue(setters.containsKey("value"));
//         Method expectedSetter = DuplicateBean.class.getMethod("setValue", Object.class);
//         assertEquals(expectedSetter, setters.get("value"));
//         // Duplicate adders: the last one wins (addItem(Object) overwrites addItem(String))
//         assertEquals(1, adders.size());
//         assertTrue(adders.containsKey("item"));
//         Method expectedAdder = DuplicateBean.class.getMethod("addItem", Object.class);
//         assertEquals(expectedAdder, adders.get("item"));
//         // --- Verify warning messages ---------------------------------------------
//         // Capture the warning strings passed to addWarn
//         ArgumentCaptor<String> warnCaptor = ArgumentCaptor.forClass(String.class);
//         verify(spyFactory, times(3)).addWarn(warnCaptor.capture());
//         // There should be exactly three warnings: one for getters, one for setters, one for adders
//         assertEquals(3, warnCaptor.getAllValues().size());
//         // Validate that each warning mentions the correct property name and class
//         String getterWarning = warnCaptor.getAllValues().get(0);
//         assertTrue(getterWarning.contains(DuplicateBean.class.getCanonicalName()));
//         assertTrue(getterWarning.contains("active"));
//         assertTrue(getterWarning.toLowerCase().contains("getter"));
//         String setterWarning = warnCaptor.getAllValues().get(1);
//         assertTrue(setterWarning.contains(DuplicateBean.class.getCanonicalName()));
//         assertTrue(setterWarning.contains("value"));
//         assertTrue(setterWarning.toLowerCase().contains("setter"));
//         String adderWarning = warnCaptor.getAllValues().get(2);
//         assertTrue(adderWarning.contains(DuplicateBean.class.getCanonicalName()));
//         assertTrue(adderWarning.contains("item"));
//         assertTrue(adderWarning.toLowerCase().contains("adder"));
//     }

    /* --------------------------------------------------------------------- *
     *  Parameterised test that drives all the scenarios above
     * --------------------------------------------------------------------- */
//     @ParameterizedTest(name = "[{index}] {0}")
//     @MethodSource("beanTestSpecs")
//     void create_VariousBeans_ValidatesMappingsAndWarnings(TestSpec spec) throws Exception {
//         if (spec.expectException) {
//             // Expected exception case (currently only null argument)
//             assertThrows(spec.exceptionClass, () -> spyFactory.create(null));
//             // No interaction with addWarn should happen for a NPE thrown before any
//             // processing, but we verify it to be safe.
//             verify(spyFactory, never()).addWarn(anyString());
//             return;
//         }
//         // Normal processing – invoke the factory
//         BeanDescription bd = spyFactory.create(spec.beanClass);
//         // Verify getter map
//         Map<String, Method> actualGetters = bd.getPropertyNameToGetter();
//         assertEquals(spec.getterMap.size(), actualGetters.size(), "Unexpected number of getters");
//         for (Map.Entry<String, String> e : spec.getterMap.entrySet()) {
//             String prop = e.getKey();
//             String expectedMethodName = e.getValue();
//             assertTrue(actualGetters.containsKey(prop), "Getter map should contain property '" + prop + "'");
//             assertEquals(expectedMethodName, actualGetters.get(prop).getName(),
//                     "Getter method name mismatch for property '" + prop + "'");
//         }
//         // Verify setter map
//         Map<String, Method> actualSetters = bd.getPropertyNameToSetter();
//         assertEquals(spec.setterMap.size(), actualSetters.size(), "Unexpected number of setters");
//         for (Map.Entry<String, String> e : spec.setterMap.entrySet()) {
//             String prop = e.getKey();
//             String expectedMethodName = e.getValue();
//             assertTrue(actualSetters.containsKey(prop), "Setter map should contain property '" + prop + "'");
//             assertEquals(expectedMethodName, actualSetters.get(prop).getName(),
//                     "Setter method name mismatch for property '" + prop + "'");
//         }
//         // Verify adder map
//         Map<String, Method> actualAdders = bd.getPropertyNameToAdder();
//         assertEquals(spec.adderMap.size(), actualAdders.size(), "Unexpected number of adders");
//         for (Map.Entry<String, String> e : spec.adderMap.entrySet()) {
//             String prop = e.getKey();
//             String expectedMethodName = e.getValue();
//             assertTrue(actualAdders.containsKey(prop), "Adder map should contain property '" + prop + "'");
//             assertEquals(expectedMethodName, actualAdders.get(prop).getName(),
//                     "Adder method name mismatch for property '" + prop + "'");
//         }
//         // Verify warning messages
//         ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
//         if (spec.warnings.isEmpty()) {
//             // No warnings expected
//             verify(spyFactory, never()).addWarn(anyString());
//         } else {
//             verify(spyFactory, times(spec.warnings.size())).addWarn(captor.capture());
//             List<String> captured = captor.getAllValues();
//             assertEquals(spec.warnings.size(), captured.size(),
//                     "Number of warning messages does not match expectation");
//             // The exact warning strings are known – compare them directly.
//             for (int i = 0; i < spec.warnings.size(); i++) {
//                 assertEquals(spec.warnings.get(i), captured.get(i),
//                         "Warning message mismatch at index " + i);
//             }
//         }
//     }
}