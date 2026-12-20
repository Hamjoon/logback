package ch.qos.logback.core.joran.util.beans;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.lang.reflect.Method;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.HashMap;

@ExtendWith(MockitoExtension.class)
class BeanDescriptionFactory_create_Test {

    /**
     * Mocked Logback context – required by the factory constructor.
     */
    @Mock
    Context mockContext;

    /**
     * The factory under test (spied so we can verify protected warnings).
     */
    BeanDescriptionFactory factory;

    /**
     * Spy wrapper that allows verification of the protected `addWarn` method.
     */
    BeanDescriptionFactory spyFactory;

    /**
     * Bean defining two `getValue` methods; the second should overwrite the first.
     */
    public static class DuplicateGettersGetFirst {

        public int getValue1() {
            return 1;
        }

        public int getValue2() {
            // second getter – should replace the first
            return 2;
        }
    }

    public static class SimpleBean {

        private String name;

        public String getName() {
            return name;
        }

        public void setName(String name) {
            this.name = name;
        }

        public void addListener(Object listener) {
            /* no‑op */
        }
    }

    public static class DuplicateGetterBean {

        private boolean active;

        public boolean isActive() {
            return active;
        }

        public boolean getActive() {
            return active;
        }
    }

    public static class DuplicateSetterBean {

        private Object value;

        public void setValue(Object v) {
            this.value = v;
        }

        public void setValue(String v) {
            this.value = v;
        }
    }

    public static class DuplicateAdderBean {

        public void addListener(String s) {
            /* first */
        }

        public void addListener(Object o) {
            /* second */
        }
    }

    public static class SingleGetter {

        public String getFoo() {
            return "foo";
        }
    }

    public static class BooleanGetter {

        public boolean isBar() {
            return true;
        }
    }

    public static class DuplicateGettersIsFirst {

        public boolean isValue() {
            return true;
        }

        public boolean getValue() {
            return false;
        }
    }

    public static class SingleSetter {

        public void setFoo(String foo) {
            /* no‑op */
        }
    }

    public static class DuplicateSetters {

        public void setBar(String s) {
            /* first */
        }

        public void setBar(Integer i) {
            /* second */
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        factory = new BeanDescriptionFactory(mockContext);
        spyFactory = Mockito.spy(factory);
    }

    @AfterEach
    void teardownAfterEach() {
        reset(mockContext);
    }

    private static Stream<Arguments> getterTestProvider() {
        return Stream.of(// Single standard getter
        Arguments.of(SingleGetter.class, "foo", "getFoo", 0), // Boolean getter using "is"
        Arguments.of(BooleanGetter.class, "bar", "isBar", 0), // Duplicate getters where the "is" method appears first – it should be kept
        Arguments.of(DuplicateGettersIsFirst.class, "value", "isValue", 1));
    }

    private static Stream<Arguments> setterTestProvider() {
        return Stream.of(// Single setter
        Arguments.of(SingleSetter.class, "foo", "setFoo", 0), // Duplicate setters – the last declared one (setBar(Integer)) should win
        Arguments.of(DuplicateSetters.class, "bar", "setBar", 1));
    }

    private static Object locateMapField(BeanDescription bd, String suffix) {
        for (Field f : BeanDescription.class.getDeclaredFields()) {
            if (Map.class.isAssignableFrom(f.getType()) && f.getName().toLowerCase().contains(suffix)) {
                try {
                    f.setAccessible(true);
                    return f.get(bd);
                } catch (IllegalAccessException e) {
                    throw new RuntimeException(e);
                }
            }
        }
        throw new RuntimeException("Unable to locate " + suffix + " map in BeanDescription");
    }

    /**
     * --------------------------------------------------------------------- *
     *  1️⃣  Simple bean – one getter, one setter, one adder.
     *      Expect no warnings and correct maps in the returned BeanDescription.
     * ---------------------------------------------------------------------
     */
    @Test
    void create_simpleBean_noWarnings() {
        BeanDescription bd = spyFactory.create(SimpleBean.class);
        assertNotNull(bd);
        assertEquals(SimpleBean.class, bd.getClazz());
        Map<String, Method> getters = getGetterMap(bd);
        Map<String, Method> setters = getSetterMap(bd);
        Map<String, Method> adders = getAdderMap(bd);
        assertEquals(1, getters.size());
        assertEquals(1, setters.size());
        assertEquals(1, adders.size());
        assertTrue(getters.containsKey("name"));
        assertTrue(setters.containsKey("name"));
        assertTrue(adders.containsKey("listener"));
        verify(spyFactory, never()).addWarn(anyString());
    }

    /**
     * --------------------------------------------------------------------- *
     *  2️⃣  Duplicate getter – both `isActive` and `getActive`.
     *      Expect a warning and the *is* getter to be kept (per implementation).
     * ---------------------------------------------------------------------
     */
    @Test
    void create_duplicateGetter_emitsWarningAndKeepsIsGetter() {
        BeanDescription bd = spyFactory.create(DuplicateGetterBean.class);
        verify(spyFactory, times(1)).addWarn(contains("multiple getters"));
        Method getter = getGetterMap(bd).get("active");
        assertNotNull(getter);
        assertEquals("isActive", getter.getName());
    }

    /**
     * --------------------------------------------------------------------- *
     *  3️⃣  Duplicate setter – two `setValue` methods with different signatures.
     *      Expect a warning and the last setter to win (as per `Map.put` semantics).
     * ---------------------------------------------------------------------
     */
    @Test
    void create_duplicateSetter_emitsWarningAndKeepsLastSetter() throws NoSuchMethodException {
        BeanDescription bd = spyFactory.create(DuplicateSetterBean.class);
        verify(spyFactory, times(1)).addWarn(contains("multiple setters"));
        Method setter = getSetterMap(bd).get("value");
        assertNotNull(setter);
        assertEquals(String.class, setter.getParameterTypes()[0]);
    }

    /**
     * --------------------------------------------------------------------- *
     *  4️⃣  Duplicate adder – two `addListener` methods.
     *      Expect a warning and the last adder to win.
     * ---------------------------------------------------------------------
     */
    @Test
    void create_duplicateAdder_emitsWarningAndKeepsLastAdder() {
        BeanDescription bd = spyFactory.create(DuplicateAdderBean.class);
        verify(spyFactory, times(1)).addWarn(contains("multiple adders"));
        Method adder = getAdderMap(bd).get("listener");
        assertNotNull(adder);
        assertEquals(Object.class, adder.getParameterTypes()[0]);
    }

    /* --------------------------------------------------------------------- *
     *  5️⃣  Getter handling – parameterized tests for various getter scenarios.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("getterTestProvider")
    void create_getterScenarios(Class<?> clazz, String propertyName, String expectedGetterName, int expectedWarningCount) {
        BeanDescription bd = spyFactory.create(clazz);
        if (expectedWarningCount == 0) {
            verify(spyFactory, never()).addWarn(anyString());
        } else {
            verify(spyFactory, times(expectedWarningCount)).addWarn(contains("multiple getters"));
        }
        Map<String, Method> getters = getGetterMap(bd);
        assertEquals(1, getters.size(), "Exactly one getter should be registered");
        Method getter = getters.get(propertyName);
        assertNotNull(getter, "Getter for property '" + propertyName + "' should exist");
        assertEquals(expectedGetterName, getter.getName(), "Expected getter method name does not match");
    }

    /* --------------------------------------------------------------------- *
     *  6️⃣  Setter handling – parameterized tests for setter scenarios.
     * --------------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("setterTestProvider")
    void create_setterScenarios(Class<?> clazz, String propertyName, String expectedSetterName, int expectedWarningCount) {
        BeanDescription bd = spyFactory.create(clazz);
        if (expectedWarningCount == 0) {
            verify(spyFactory, never()).addWarn(anyString());
        } else {
            verify(spyFactory, times(expectedWarningCount)).addWarn(contains("multiple setters"));
        }
        Map<String, Method> setters = getSetterMap(bd);
        assertEquals(1, setters.size(), "Exactly one setter should be registered");
        Method setter = setters.get(propertyName);
        assertNotNull(setter, "Setter for property '" + propertyName + "' should exist");
        assertEquals(expectedSetterName, setter.getName(), "Expected setter method name does not match");
    }

    /* --------------------------------------------------------------------- *
     *  7️⃣  Null handling – passing a null class should raise NPE.
     * --------------------------------------------------------------------- */
    @Test
    void create_nullClass_throwsNullPointerException() {
        assertThrows(NullPointerException.class, () -> spyFactory.create(null));
    }

    /**
     * Helper to obtain the getter map via reflection (compatible with different Logback versions).
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Method> getGetterMap(BeanDescription bd) {
        Map<String, Method> original = (Map<String, Method>) locateMapField(bd, "getter");
        // Filter out the unwanted "class" property (originating from Object#getClass())
        Map<String, Method> filtered = new HashMap<>();
        for (Map.Entry<String, Method> e : original.entrySet()) {
            if (!"class".equals(e.getKey())) {
                filtered.put(e.getKey(), e.getValue());
            }
        }
        return filtered;
    }

    /**
     * Helper to obtain the setter map via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Method> getSetterMap(BeanDescription bd) {
        return (Map<String, Method>) locateMapField(bd, "setter");
    }

    /**
     * Helper to obtain the adder map via reflection.
     */
    @SuppressWarnings("unchecked")
    private static Map<String, Method> getAdderMap(BeanDescription bd) {
        return (Map<String, Method>) locateMapField(bd, "adder");
    }
}
