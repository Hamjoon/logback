package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.jupiter.api.*;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.FileInputStream;
import java.time.DayOfWeek;
import java.util.*;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class PropertySetter_getByConcreteType_Test {

    private static Context context;

    private static BeanDescriptionCache beanDescriptionCache;

    private PropertySetter setter;

    /**
     * Simple bean used only for reflection‑based method lookup.
     */
    static class DummyBean {

        public void setConcrete(String s) {
            /* no‑op */
        }

        public void setNumber(Number n) {
            /* no‑op */
        }

        public void setInterface(List<String> list) {
            /* no‑op */
        }

        public void noParams() {
            /* no‑op */
        }
    }

    /**
     * Simple bean used only for reflection‑based method lookup.
     */
    static class TestMethods {

        public void noParamMethod() {
            /* no‑op */
        }

        public void setArrayList(ArrayList<String> list) {
            /* no‑op */
        }

        public void setAbstractList(AbstractList<String> list) {
            /* no‑op */
        }

        public void setList(List<String> list) {
            /* no‑op */
        }

        public void setInt(int i) {
            /* no‑op */
        }

        public void setStringArray(String[] arr) {
            /* no‑op */
        }

        public void setEnum(DayOfWeek day) {
            /* no‑op */
        }

        public void setAnnotation(Override annotation) {
            /* no‑op */
        }

        public void setFileInputStream(FileInputStream fis) {
            /* no‑op */
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        context = new ContextBase();
        beanDescriptionCache = new BeanDescriptionCache(context);
    }

    @BeforeEach
    void setupBeforeEach() {
        // the target object can be any object; we use DummyBean itself.
        setter = new PropertySetter(beanDescriptionCache, new DummyBean());
        // Setting the context is not required for getByConcreteType,
        // but keeping the same behaviour as the original test suite.
        setter.setContext(context);
    }

    /**
     * Supplies a stream of arguments for the parameterized test.
     *
     * Each element consists of:
     * <ul>
     *   <li>property name (unused by the method but kept for readability)</li>
     *   <li>Method object to be passed to {@code getByConcreteType}</li>
     *   <li>Expected result class (null means we expect {@code null})</li>
     * </ul>
     */
    private static Stream<Arguments> provideMethodsForByConcreteType() throws NoSuchMethodException {
        return Stream.of(// concrete class parameter – java.util.ArrayList
        Arguments.of("listProperty", TestMethods.class.getMethod("setArrayList", ArrayList.class), ArrayList.class), // abstract class parameter – java.util.AbstractList
        Arguments.of("abstractListProperty", TestMethods.class.getMethod("setAbstractList", AbstractList.class), null), // interface parameter – java.util.List
        Arguments.of("listInterfaceProperty", TestMethods.class.getMethod("setList", List.class), null), // primitive type parameter – int
        Arguments.of("intProperty", TestMethods.class.getMethod("setInt", int.class), null), // array type parameter – String[]
        Arguments.of("stringArrayProperty", TestMethods.class.getMethod("setStringArray", String[].class), null), // enum type parameter – java.time.DayOfWeek
        Arguments.of("enumProperty", TestMethods.class.getMethod("setEnum", DayOfWeek.class), null), // annotation type parameter – java.lang.Override
        Arguments.of("annotationProperty", TestMethods.class.getMethod("setAnnotation", Override.class), null), // concrete class without public no‑arg constructor – FileInputStream
        Arguments.of("fileInputStreamProperty", TestMethods.class.getMethod("setFileInputStream", FileInputStream.class), null));
    }

    /**
     * When the supplied method has no parameters {@code getParameterClassForMethod}
     * returns {@code null} and consequently {@code getByConcreteType} must return {@code null}.
     */
    @Test
    void returnsNullWhenMethodHasNoParameters() throws Exception {
        Method method = TestMethods.class.getMethod("noParamMethod");
        Class<?> result = setter.getByConcreteType("any", method);
        assertNull(result, "Expected null because the method has no parameters");
    }

    /**
     * When the method's single parameter type is not unequivocally instantiable
     * (e.g. an abstract class or interface) the method should return {@code null}.
     */
    @Test
    void returnsNullWhenParameterTypeIsNotInstantiable() throws Exception {
        // Number is abstract → not unequivocally instantiable
        // primitive case
        Method method = TestMethods.class.getMethod("setInt", int.class);
        Class<?> result = setter.getByConcreteType("any", method);
        assertNull(result, "Expected null because primitive int is not instantiable");
    }

    /**
     * When the method's single parameter type is a concrete, instantiable class
     * (e.g. {@link String}) the method must return that class.
     */
    @Test
    void returnsConcreteClassWhenParameterIsInstantiable() throws Exception {
        Method method = TestMethods.class.getMethod("setArrayList", ArrayList.class);
        Class<?> result = setter.getByConcreteType("any", method);
        assertNotNull(result, "Expected a non‑null class for a concrete parameter type");
        assertEquals(ArrayList.class, result, "Expected the concrete parameter type to be returned");
    }

    /**
     * An additional sanity check: a method whose parameter is a concrete
     * collection implementation (e.g. {@link java.util.ArrayList}) should also be
     * considered unequivocally instantiable.
     */
    @Test
    void returnsConcreteCollectionClassWhenParameterIsInstantiable() throws Exception {
        Method method = DummyBean.class.getMethod("setInterface", List.class);
        // The parameter type is the interface List, which is not instantiable,
        // therefore the result must be null.
        Class<?> result = setter.getByConcreteType("any", method);
        assertNull(result, "Expected null because List is an interface, not a concrete class");
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("provideMethodsForByConcreteType")
    void getByConcreteType_variousScenarios(String propertyName, Method relevantMethod, Class<?> expected) {
        Class<?> result = setter.getByConcreteType(propertyName, relevantMethod);
        assertEquals(expected, result, () -> String.format("For property '%s' expected %s but got %s", propertyName, expected == null ? "null" : expected.getName(), result == null ? "null" : result.getName()));
    }

    /**
     * Passing a {@code null} {@link Method} should cause a {@link NullPointerException}
     * to be thrown (the helper method dereferences the argument).
     */
    @Test
    void getByConcreteType_nullMethod_throwsNPE() {
        assertThrows(NullPointerException.class, () -> setter.getByConcreteType("anyProperty", null), "Expected NullPointerException when relevantMethod is null");
    }
}