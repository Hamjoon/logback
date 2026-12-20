package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class BeanDescription_getAdder_Test {

    private BeanDescription beanDescription;

    private Method adderMethod;

    private Method addItemMethod;

    private Method addSecondMethod;

    /**
     * Concrete subclass exposing the protected constructor of {@link BeanDescription}.
     */
    private static class TestBeanDescription extends BeanDescription {

        public TestBeanDescription(Class<?> clazz, Map<String, Method> getterMap, Map<String, Method> setterMap, Map<String, Method> adderMap) {
            super(clazz, getterMap, setterMap, adderMap);
        }
    }

    /* -------------------------------------------------------------
     * Helper beans – only the methods we need for the tests are defined.
     * ------------------------------------------------------------- */
    public static class TestBean {

        public void addItem(String item) {
            /* no‑op */
        }

        public void addSecond(int i) {
            /* no‑op */
        }
    }

    @BeforeEach
    void setupBeforeEach() throws NoSuchMethodException {
        // Obtain the Method object that represents the adder we want to expose.
        adderMethod = TestBean.class.getMethod("addItem", String.class);
        // Build the property‑name‑to‑adder map.
        Map<String, Method> propertyNameToAdder = new HashMap<>();
        // The property name used by BeanDescription is the lower‑camel‑cased version
        // of the bean property (e.g. "item" for an addItem method).
        propertyNameToAdder.put("item", adderMethod);
        // Create the BeanDescription instance under test.
        beanDescription = new TestBeanDescription(TestBean.class, // getters
        Collections.emptyMap(), // setters
        Collections.emptyMap(), // adders
        propertyNameToAdder);
        addItemMethod = TestBean.class.getMethod("addItem", String.class);
        addSecondMethod = TestBean.class.getMethod("addSecond", int.class);
    }

    /* -------------------------------------------------------------
     *  Parameter providers for the various “null‑result” scenarios.
     * ------------------------------------------------------------- */
    private static Stream<Arguments> nullResultProvider() {
        return Stream.of(// property present but using a different key (case‑sensitive)
        Arguments.of("AddItem", "case sensitivity"), // leading/trailing whitespace
        Arguments.of(" addItem ", "whitespace trimmed key mismatch"), // empty string
        Arguments.of("", "empty string property name"), // null property name
        Arguments.of(null, "null property name"), // unknown key
        Arguments.of("nonExisting", "property absent in map"));
    }

    @Test
    void getAdder_returnsMethodWhenPropertyExists() {
        // Build a map that contains the key exactly as we will query it.
        Map<String, Method> adderMap = new HashMap<>();
        adderMap.put("addItem", addItemMethod);
        beanDescription = new TestBeanDescription(TestBean.class, Collections.emptyMap(), Collections.emptyMap(), adderMap);
        // when
        Method result = beanDescription.getAdder("addItem");
        // then
        assertNotNull(result, "Expected a non‑null Method for existing property");
        assertSame(addItemMethod, result, "Returned Method should be the exact instance stored in the map");
    }

    @Test
    void getAdder_returnsNullWhenPropertyDoesNotExist() {
        // given
        String unknownProperty = "unknown";
        // when
        Method result = beanDescription.getAdder(unknownProperty);
        // then
        assertNull(result, "Expected null when the property name is not present in the adder map");
    }

    /* -------------------------------------------------------------
     *  2. Parameterized tests for all cases that must return {@code null}.
     * ------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] {1}")
    @MethodSource("nullResultProvider")
    void getAdder_returnsNullForInvalidLookup(String propertyName, String description) {
        // Map contains a single valid entry; all other look‑ups should yield null.
        Map<String, Method> adderMap = new HashMap<>();
        adderMap.put("addItem", addItemMethod);
        beanDescription = new TestBeanDescription(TestBean.class, Collections.emptyMap(), Collections.emptyMap(), adderMap);
        // when
        Method result = beanDescription.getAdder(propertyName);
        // then
        assertNull(result, "Expected null for " + description);
    }

    /* -------------------------------------------------------------
     *  3. Empty internal map – any lookup returns null.
     * ------------------------------------------------------------- */
    @Test
    void getAdder_returnsNullWhenMapIsEmpty() {
        beanDescription = new TestBeanDescription(TestBean.class, Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap());
        assertNull(beanDescription.getAdder("anyName"), "When the adder map is empty, any property name should resolve to null");
    }

    /* -------------------------------------------------------------
     *  4. Multiple entries – the correct Method is returned.
     * ------------------------------------------------------------- */
    @Test
    void getAdder_multipleEntries_correctMethodReturned() {
        Map<String, Method> adderMap = new HashMap<>();
        adderMap.put("addItem", addItemMethod);
        adderMap.put("addSecond", addSecondMethod);
        beanDescription = new TestBeanDescription(TestBean.class, Collections.emptyMap(), Collections.emptyMap(), adderMap);
        Method result = beanDescription.getAdder("addSecond");
        assertNotNull(result, "Expected a non‑null Method for existing key 'addSecond'");
        assertSame(addSecondMethod, result, "Returned Method must correspond to the 'addSecond' entry");
    }

    /* -------------------------------------------------------------
     *  5. Internal map is {@code null} – expect NullPointerException.
     * ------------------------------------------------------------- */
    @Test
    void getAdder_throwsNullPointerExceptionWhenMapIsNull() {
        beanDescription = new TestBeanDescription(TestBean.class, Collections.emptyMap(), Collections.emptyMap(), // deliberately pass null
        null);
        assertThrows(NullPointerException.class, () -> beanDescription.getAdder("anyName"), "Calling getAdder with a null internal map should throw NPE");
    }

    /* -------------------------------------------------------------
     *  6. Map contains a non‑Method value – expect ClassCastException.
     * ------------------------------------------------------------- */
    @Test
    @SuppressWarnings("unchecked")
    void getAdder_throwsClassCastExceptionWhenValueIsNotMethod() {
        // Create a raw map so we can put a non‑Method value.
        Map rawMap = new HashMap<>();
        rawMap.put("invalidKey", "I am not a Method");
        // unchecked cast
        Map<String, Method> adderMap = rawMap;
        beanDescription = new TestBeanDescription(TestBean.class, Collections.emptyMap(), Collections.emptyMap(), adderMap);
        // The cast happens inside getAdder when the Map is accessed.
        assertThrows(ClassCastException.class, () -> beanDescription.getAdder("invalidKey"), "A non‑Method value in the map should cause a ClassCastException");
    }
}