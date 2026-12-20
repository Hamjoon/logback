package ch.qos.logback.core.joran.util.beans;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.time.DayOfWeek;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class BeanDescription_getClazz_Test {

    /**
     * Instance used in the {@code @Test} methods.
     */
    private BeanDescription beanDescription;

    /**
     * A concrete subclass that simply forwards the arguments to the protected constructor.
     */
    private static class TestBeanDescription extends BeanDescription {

        TestBeanDescription(Class<?> clazz, Map<String, Method> getterMap, Map<String, Method> setterMap, Map<String, Method> adderMap) {
            super(clazz, getterMap, setterMap, adderMap);
        }
    }

    /**
     * A dummy class used as the “clazz” argument for the BeanDescription constructor.
     */
    private static class DummyBean {
        // No members needed – the class merely serves as a type token.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create an instance with a known class (DummyBean) – the original test still relies on this.
        Map<String, Method> emptyMap = Collections.emptyMap();
        beanDescription = new TestBeanDescription(DummyBean.class, emptyMap, emptyMap, emptyMap);
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset the instance reference – not strictly required but keeps the test tidy.
        beanDescription = null;
    }

    /**
     * Supplies the arguments for {@link #getClazz_returnsProvidedClass(Class, Class)}.
     *
     * Each {@link Arguments} consists of:
     * <ul>
     *   <li>the class to pass to the {@code BeanDescription} constructor</li>
     *   <li>the expected result from {@code getClazz()}</li>
     * </ul>
     */
    private static Stream<Arguments> provideClazzArguments() {
        return Stream.of(// Basic functionality group
        Arguments.of(String.class, String.class), Arguments.of(int.class, int.class), Arguments.of(null, null), // Diverse class types group
        Arguments.of(String[].class, String[].class), Arguments.of(double.class, double.class), Arguments.of(java.util.List.class, java.util.List.class), Arguments.of(DayOfWeek.class, DayOfWeek.class), Arguments.of(Override.class, Override.class));
    }

    @Test
    void getClazz_returnsClassProvidedAtConstruction() {
        // GIVEN – the beanDescription was created in @BeforeEach with DummyBean.class
        // WHEN
        Class<?> result = beanDescription.getClazz();
        // THEN
        assertNotNull(result, "The returned class should not be null");
        assertEquals(DummyBean.class, result, "BeanDescription#getClazz() must return the class supplied to the constructor");
    }

    /**
     * Parameterized test that verifies {@link BeanDescription#getClazz()} returns exactly the
     * {@link Class} instance supplied to the constructor for a wide range of class types.
     *
     * The test data originates from the JSON test cases supplied in the task description.
     */
    @ParameterizedTest(name = "[{index}] getClazz() with input {0} should return {1}")
    @MethodSource("provideClazzArguments")
    void getClazz_returnsProvidedClass(Class<?> inputClazz, Class<?> expectedClazz) {
        // GIVEN – a BeanDescription built with the supplied class (or null)
        BeanDescription bd = new TestBeanDescription(inputClazz, Collections.emptyMap(), Collections.emptyMap(), Collections.emptyMap());
        // WHEN
        Class<?> actual = bd.getClazz();
        // THEN – compare with the expected value (null is handled by assertNull)
        if (expectedClazz == null) {
            assertNull(actual, "Expected getClazz() to return null when constructed with null");
        } else {
            assertNotNull(actual, "Expected a non‑null Class object");
            assertEquals(expectedClazz, actual, "BeanDescription#getClazz() must return the exact Class supplied at construction");
        }
    }
}