package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class BeanDescription_getGetter_Test {

    private BeanDescription beanDescription;

    private Method nameGetter;

    /**
     * A simple bean used only for obtaining Method objects via reflection.
     */
    static class SampleBean {

        public String getName() {
            return null;
        }

        public void setName(String name) {
        }

        public void addListener(Object listener) {
        }
    }

    /**
     * Concrete subclass exposing the protected constructor of {@link BeanDescription}.
     */
    static class TestableBeanDescription extends BeanDescription {

        TestableBeanDescription(Class<?> clazz, Map<String, Method> getters, Map<String, Method> setters, Map<String, Method> adders) {
            super(clazz, getters, setters, adders);
        }
    }

    /**
     * Simple bean used only for obtaining {@link Method} objects via reflection.
     */
    static class TestBean {

        public String getFoo() {
            return null;
        }

        public String getAlpha() {
            return null;
        }

        public String getBeta() {
            return null;
        }

        public String getEmpty() {
            return null;
        }

        public String getSpace() {
            return null;
        }
        // No getter for "nullMethod" – we will store a null value explicitly.
    }

    @BeforeEach
    void setupBeforeEach() throws NoSuchMethodException {
        // Obtain the Method object for SampleBean#getName()
        nameGetter = SampleBean.class.getMethod("getName");
        // Build the maps required by the BeanDescription constructor.
        Map<String, Method> getterMap = new HashMap<>();
        getterMap.put("name", nameGetter);
        Map<String, Method> setterMap = Collections.emptyMap();
        Map<String, Method> adderMap = Collections.emptyMap();
        // Instantiate the concrete testable subclass.
        beanDescription = new TestableBeanDescription(SampleBean.class, getterMap, setterMap, adderMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset fields to help GC and avoid accidental cross‑test contamination.
        beanDescription = null;
        nameGetter = null;
        // help GC and avoid cross‑test contamination
        beanDescription = null;
    }

    /**
     * Helper that creates a {@link TestableBeanDescription} with the supplied getter map.
     */
    private static BeanDescription createDescription(Map<String, Method> getterMap) {
        return new TestableBeanDescription(TestBean.class, getterMap, Collections.emptyMap(), Collections.emptyMap());
    }

    /**
     * Provides arguments for the "basic functionality" group.
     * Each entry contains:
     *   - property name to look up,
     *   - expected {@link Method} (or {@code null}),
     *   - a short description (used only for readability).
     */
    private static Stream<Arguments> basicFunctionalityProvider() throws NoSuchMethodException {
        Method fooMethod = TestBean.class.getMethod("getFoo");
        // Map with a single entry "foo" → getFoo()
        Map<String, Method> map = new HashMap<>();
        map.put("foo", fooMethod);
        return Stream.of(// existing entry
        Arguments.of("foo", fooMethod, "existing property should return its Method"), // missing entry
        Arguments.of("bar", null, "missing property should return null"), // null key – HashMap permits null keys
        Arguments.of(null, null, "null key should return null"), // empty map – any lookup yields null
        Arguments.of("any", null, "lookup on empty map returns null"));
    }

    private static Stream<Arguments> multipleEntriesProvider() throws NoSuchMethodException {
        Method alpha = TestBean.class.getMethod("getAlpha");
        Method beta = TestBean.class.getMethod("getBeta");
        Map<String, Method> map = new HashMap<>();
        map.put("alpha", alpha);
        map.put("beta", beta);
        return Stream.of(Arguments.of("alpha", alpha, "alpha should map to getAlpha"), Arguments.of("beta", beta, "beta should map to getBeta"));
    }

    @Test
    void getGetter_returnsCorrectMethodWhenPropertyExists() {
        // given
        String propertyName = "name";
        // when
        Method result = beanDescription.getGetter(propertyName);
        // then
        assertNotNull(result, "Getter should not be null for an existing property");
        assertEquals(nameGetter, result, "Returned Method should be the one registered for the property");
    }

    @Test
    void getGetter_returnsNullWhenPropertyDoesNotExist() {
        // given
        String unknownProperty = "age";
        // when
        Method result = beanDescription.getGetter(unknownProperty);
        // then
        assertNull(result, "Getter should be null for a property that is not registered");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("basicFunctionalityProvider")
    void getGetter_basicFunctionality(String propertyName, Method expectedMethod, String _description) throws Exception {
        // Build the appropriate map for the test case.
        Map<String, Method> getterMap = new HashMap<>();
        // Only populate when we have a non‑null expected method (i.e., the "foo" case).
        if (expectedMethod != null) {
            getterMap.put("foo", expectedMethod);
        }
        beanDescription = createDescription(getterMap);
        // Act
        Method result = beanDescription.getGetter(propertyName);
        // Assert
        assertEquals(expectedMethod, result, () -> "Unexpected result for property '" + propertyName + "'");
    }

    @Test
    void getGetter_emptyStringKey_returnsCorrespondingMethod() throws Exception {
        Method emptyMethod = TestBean.class.getMethod("getEmpty");
        Map<String, Method> map = new HashMap<>();
        map.put("", emptyMethod);
        beanDescription = createDescription(map);
        Method result = beanDescription.getGetter("");
        assertNotNull(result, "Getter for empty string key should not be null");
        assertEquals(emptyMethod, result, "Returned method must match the one registered for \"\"");
    }

    @Test
    void getGetter_whitespaceKey_returnsCorrespondingMethod() throws Exception {
        Method spaceMethod = TestBean.class.getMethod("getSpace");
        Map<String, Method> map = new HashMap<>();
        map.put(" ", spaceMethod);
        beanDescription = createDescription(map);
        Method result = beanDescription.getGetter(" ");
        assertNotNull(result, "Getter for whitespace key should not be null");
        assertEquals(spaceMethod, result, "Returned method must match the one registered for \" \"");
    }

    @ParameterizedTest(name = "{2}")
    @MethodSource("multipleEntriesProvider")
    void getGetter_multipleEntries(String propertyName, Method expectedMethod, String _description) throws Exception {
        // Build map once (contains both entries)
        Map<String, Method> map = new HashMap<>();
        map.put("alpha", TestBean.class.getMethod("getAlpha"));
        map.put("beta", TestBean.class.getMethod("getBeta"));
        beanDescription = createDescription(map);
        Method result = beanDescription.getGetter(propertyName);
        assertEquals(expectedMethod, result);
    }

    @Test
    void getGetter_distinctStringInstanceSameContent() throws Exception {
        Method fooMethod = TestBean.class.getMethod("getFoo");
        Map<String, Method> map = new HashMap<>();
        map.put("foo", fooMethod);
        beanDescription = createDescription(map);
        // Use a distinct String object that is equal but not the same reference.
        String distinctKey = new String("foo");
        Method result = beanDescription.getGetter(distinctKey);
        assertNotNull(result, "Getter should be found even with a distinct String instance");
        assertEquals(fooMethod, result);
    }

    @Test
    void getGetter_keyMappedToNullReturnsNull() throws Exception {
        // Map contains a key whose value is null.
        Map<String, Method> map = new HashMap<>();
        map.put("nullMethod", null);
        beanDescription = createDescription(map);
        Method result = beanDescription.getGetter("nullMethod");
        assertNull(result, "Getter should return null when the map entry's value is null");
    }

    @Test
    void getGetter_caseSensitivity() throws Exception {
        Method fooMethod = TestBean.class.getMethod("getFoo");
        Map<String, Method> map = new HashMap<>();
        // capital F
        map.put("Foo", fooMethod);
        beanDescription = createDescription(map);
        // Lower‑case lookup must fail because keys are case‑sensitive.
        Method result = beanDescription.getGetter("foo");
        assertNull(result, "Lookup should be case‑sensitive; \"foo\" must not match \"Foo\"");
    }

    @Test
    void getGetter_internalMapIsNull_throwsNPE() throws Exception {
        // Normal construction first.
        beanDescription = createDescription(Collections.emptyMap());
        // Use reflection to set the private final field to null.
        Field field = BeanDescription.class.getDeclaredField("propertyNameToGetter");
        field.setAccessible(true);
        field.set(beanDescription, null);
        // The method should now throw NPE when invoked.
        assertThrows(NullPointerException.class, () -> beanDescription.getGetter("any"), "Calling getGetter with a null internal map should throw NPE");
    }
}