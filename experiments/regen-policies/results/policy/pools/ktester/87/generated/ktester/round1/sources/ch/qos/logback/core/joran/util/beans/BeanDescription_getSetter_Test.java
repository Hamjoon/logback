package ch.qos.logback.core.joran.util.beans;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BeanDescription_getSetter_Test {

    private BeanDescription beanDescription;

    private Method fooSetter;
    private Method barSetter;
    private Method ageSetter;

    /**
     * Simple bean used only for obtaining {@link Method} instances via reflection.
     */
    static class SampleBean {

        public void setFoo(String value) {
            /* no‑op */
        }

        public void setBar(int value) {
            /* no‑op */
        }

        public void setAge(int value) {
            /* no‑op */
        }
    }

    /**
     * Concrete subclass that exposes the protected constructor of {@link BeanDescription}.
     * This allows us to inject our own maps for testing.
     */
    private static class TestableBeanDescription extends BeanDescription {

        TestableBeanDescription(Class<?> clazz,
                                Map<String, Method> getters,
                                Map<String, Method> setters,
                                Map<String, Method> adders) {
            super(clazz, getters, setters, adders);
        }
    }

    @BeforeEach
    void setupBeforeEach() throws NoSuchMethodException {
        // Obtain Method objects for the setters we want to expose.
        fooSetter = SampleBean.class.getMethod("setFoo", String.class);
        barSetter = SampleBean.class.getMethod("setBar", int.class);
        ageSetter = SampleBean.class.getMethod("setAge", int.class);

        // Build the property‑name‑to‑setter map expected by BeanDescription.
        Map<String, Method> setterMap = new HashMap<>();
        setterMap.put("foo", fooSetter);
        setterMap.put("bar", barSetter);
        setterMap.put("age", ageSetter);

        // The other maps can be empty – they are not used in these tests.
        Map<String, Method> getterMap = Collections.emptyMap();
        Map<String, Method> adderMap = Collections.emptyMap();

        // Create the instance under test.
        beanDescription = new TestableBeanDescription(SampleBean.class,
                getterMap, setterMap, adderMap);
    }

    @AfterEach
    void teardownAfterEach() {
        beanDescription = null;
        fooSetter = null;
        barSetter = null;
        ageSetter = null;
    }

    /**
     * Provides a stream of arguments: property name and the expected {@link Method}
     * instance that should be returned by {@code getSetter}.
     */
    private static Stream<Arguments> existingPropertyProvider() throws Exception {
        return Stream.of(
                Arguments.of("foo", SampleBean.class.getMethod("setFoo", String.class)),
                Arguments.of("bar", SampleBean.class.getMethod("setBar", int.class)),
                Arguments.of("age", SampleBean.class.getMethod("setAge", int.class))
        );
    }

    @Test
    void getSetter_returnsCorrectMethod_whenPropertyExists() {
        // given
        String propertyName = "foo";

        // when
        Method result = beanDescription.getSetter(propertyName);

        // then
        assertNotNull(result, "Expected a non‑null Method for existing property");
        assertEquals(fooSetter, result, "Returned Method should match the registered setter");
    }

    @Test
    void getSetter_returnsCorrectMethod_forAnotherProperty() {
        // given
        String propertyName = "bar";

        // when
        Method result = beanDescription.getSetter(propertyName);

        // then
        assertNotNull(result);
        assertEquals(barSetter, result);
    }

    @Test
    void getSetter_returnsNull_whenPropertyDoesNotExist() {
        // given
        String unknownProperty = "baz";

        // when
        Method result = beanDescription.getSetter(unknownProperty);

        // then
        assertNull(result, "Expected null for a property name that was not registered");
    }

    @ParameterizedTest(name = "[{index}] getSetter(''{0}'') returns expected Method")
    @MethodSource("existingPropertyProvider")
    void testGetSetter_ExistingProperty(String propertyName, Method expectedMethod) {
        // when
        Method result = beanDescription.getSetter(propertyName);

        // then
        assertNotNull(result,
                () -> "Expected a non‑null Method for existing property '" + propertyName + "'");
        assertEquals(expectedMethod, result,
                () -> "Returned Method does not match the registered setter for property '" + propertyName + "'");
    }

    @Test
    void testGetSetter_NullMap_throwsNullPointerException() {
        // Build a BeanDescription with a null setter map.
        TestableBeanDescription descriptionWithNullMap = new TestableBeanDescription(
                SampleBean.class,
                Collections.emptyMap(),
                null,                     // null setter map
                Collections.emptyMap());

        // The call should throw NPE because the implementation does a .get() on a null map.
        assertThrows(NullPointerException.class,
                () -> descriptionWithNullMap.getSetter("any"),
                "Expected NullPointerException when propertyNameToSetter map is null");
    }
}