package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.util.AggregationType;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import java.util.List;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class PropertySetter_getDefaultClassNameByAnnonation_Test {

    /**
     * Test fixtures **
     */
    private static Context context;

    private static BeanDescriptionCache beanCache;

    private PropertySetter setter;

    private TestBean testBean;

    /**
     * Dummy classes used in the tests **
     */
    static class SwimmingPoolImpl {
    }

    static class LargeSwimmingPoolImpl {
    }

    /**
     * Bean that contains a setter method annotated with {@link DefaultClass}
     * and another setter without the annotation.
     */
    static class TestBean {

        @DefaultClass(SwimmingPoolImpl.class)
        public void setSwimmingPool(SwimmingPoolImpl sp) {
            // no‑op – only the annotation is relevant for the test
        }

        @DefaultClass(LargeSwimmingPoolImpl.class)
        public void setLargeSwimmingPool(LargeSwimmingPoolImpl sp) {
            // no‑op
        }

        // No @DefaultClass annotation – should yield {@code null}
        public void setNoAnnotation(Object obj) {
            // no‑op
        }
    }

    /**
     * Expected class for the first JSON case
     */
    static class DefaultAnnotatedClass {
    }

    /**
     * Expected class for the class‑level annotation case (simulated via stubbing)
     */
    static class ClassAnnotatedWithDefaultClass {

        public void someMethod() {
        }
    }

    static class ClassAnnotatedDefault {
    }

    /**
     * Expected class for the method‑level annotation case
     */
    static class MethodAnnotatedWithDefaultClass {

        @DefaultClass(MethodAnnotatedDefault.class)
        public void annotatedMethod() {
        }
    }

    static class MethodAnnotatedDefault {
    }

    /**
     * Super‑class annotated – used to test inheritance (simulated via stubbing)
     */
    static class SuperClassAnnotated {

        public void inheritedMethod() {
        }
    }

    static class InheritedAnnotatedClass {
    }

    /**
     * Sub‑class that inherits the annotation from {@link SuperClassAnnotated}
     */
    static class SubClassExtendingAnnotated extends SuperClassAnnotated {
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a real Context is cheap and required by BeanDescriptionCache
        context = new ContextBase();
        beanCache = new BeanDescriptionCache(context);
    }

    @BeforeEach
    void setupBeforeEach() throws Exception {
        testBean = new TestBean();
        setter = new PropertySetter(beanCache, testBean);
        // PropertySetter extends ContextAwareBase – we must set the context
        setter.setContext(context);
    }

    /**
     * Supplies the arguments for {@link #testGetDefaultClassNameByAnnonation_normal}.
     *
     * Each {@link Arguments} entry corresponds to a JSON test case:
     * <ul>
     *   <li>property name</li>
     *   <li>relevant {@link Method} (may be {@code null})</li>
     *   <li>expected class (or {@code null})</li>
     *   <li>human readable description</li>
     * </ul>
     */
    private static Stream<Arguments> provideNormalCases() throws Exception {
        return Stream.of(// 1. Annotation present on the supplied method (simulated via stub)
        Arguments.of("someProperty", String.class.getMethod("length"), DefaultAnnotatedClass.class, "Annotation present on method – should return DefaultAnnotatedClass"), // 2. No annotation found – should return null
        Arguments.of("anotherProperty", List.class.getMethod("size"), null, "No annotation – should return null"), // 3. Null property name – getAnnotation stub returns null
        Arguments.of(null, Object.class.getMethod("toString"), null, "Null property name – should return null"), // 4. Null relevantMethod – should safely return null
        Arguments.of("nullMethodProperty", null, null, "Null relevantMethod – should return null"), // 5. Both name and method null – should return null
        Arguments.of(null, null, null, "Both name and method null – should return null"), // 6. Class‑level @DefaultClass annotation (simulated via stub)
        Arguments.of("anyProperty", ClassAnnotatedWithDefaultClass.class.getMethod("someMethod"), ClassAnnotatedDefault.class, "Class‑level annotation – should return ClassAnnotatedDefault"), // 7. Method‑level @DefaultClass annotation with empty property name
        Arguments.of("", MethodAnnotatedWithDefaultClass.class.getMethod("annotatedMethod"), MethodAnnotatedDefault.class, "Method‑level annotation with empty name – should return MethodAnnotatedDefault"), // 8. Inherited annotation from superclass
        Arguments.of("propertyWithInheritedAnnotation", SubClassExtendingAnnotated.class.getMethod("inheritedMethod"), InheritedAnnotatedClass.class, "Inherited annotation – should return InheritedAnnotatedClass"));
    }

    /**
     * Supplies arguments for {@link #testGetDefaultClassNameByAnnonation_exceptions}.
     *
     * Each entry mirrors a JSON test case, providing the property name,
     * the method, the exception class that must be thrown, and a description.
     */
    private static Stream<Arguments> provideExceptionCases() throws Exception {
        return Stream.of(// 1. getAnnotation throws NullPointerException
        Arguments.of("anyProperty", String.class.getMethod("length"), NullPointerException.class, "getAnnotation throws NullPointerException – should propagate"), // 2. getAnnotation throws IllegalArgumentException (invalid name)
        Arguments.of("invalid!Name", List.class.getMethod("size"), IllegalArgumentException.class, "getAnnotation throws IllegalArgumentException – should propagate"), // 3. getAnnotation throws SecurityException (reflective access issue)
        Arguments.of("secureProperty", Object.class.getMethod("toString"), SecurityException.class, "getAnnotation throws SecurityException – should propagate"), // 4. getAnnotation returns an annotation whose value() throws RuntimeException
        Arguments.of("propertyWithFaultyAnnotation", String.class.getMethod("length"), RuntimeException.class, "Annotation.value() throws RuntimeException – should propagate"));
    }

    @Test
    void returnsClassWhenAnnotationPresent() {
        // The property name "swimmingPool" maps to the method setSwimmingPool(...)
        Method relevantMethod = setter.getRelevantMethod("swimmingPool", AggregationType.AS_COMPLEX_PROPERTY);
        assertNotNull(relevantMethod, "Relevant method should be found");
        Class<?> defaultClass = setter.getDefaultClassNameByAnnonation("swimmingPool", relevantMethod);
        assertEquals(SwimmingPoolImpl.class, defaultClass, "Method annotated with @DefaultClass should return the declared class");
    }

    @Test
    void returnsClassWhenAnnotationPresentForCollectionLikeProperty() {
        // The property name "largeSwimmingPool" maps to setLargeSwimmingPool(...)
        Method relevantMethod = setter.getRelevantMethod("largeSwimmingPool", AggregationType.AS_COMPLEX_PROPERTY);
        assertNotNull(relevantMethod, "Relevant method should be found");
        Class<?> defaultClass = setter.getDefaultClassNameByAnnonation("largeSwimmingPool", relevantMethod);
        assertEquals(LargeSwimmingPoolImpl.class, defaultClass, "Method annotated with @DefaultClass should return the declared class");
    }

    @Test
    void returnsNullWhenNoAnnotationPresent() {
        // The property name "noAnnotation" maps to setNoAnnotation(...)
        Method relevantMethod = setter.getRelevantMethod("noAnnotation", AggregationType.AS_COMPLEX_PROPERTY);
        assertNotNull(relevantMethod, "Relevant method should be found");
        Class<?> defaultClass = setter.getDefaultClassNameByAnnonation("noAnnotation", relevantMethod);
        assertNull(defaultClass, "When the method lacks @DefaultClass the result must be null");
    }

    @Test
    void returnsNullWhenRelevantMethodIsNull() {
        // Asking for a non‑existent property yields a null Method
        Method irrelevant = setter.getRelevantMethod("nonExistingProperty", AggregationType.AS_COMPLEX_PROPERTY);
        assertNull(irrelevant, "No method should be found for an unknown property");
        // The focal method should safely handle a null Method argument
        Class<?> result = setter.getDefaultClassNameByAnnonation("nonExistingProperty", null);
        assertNull(result, "Result must be null when the supplied Method is null");
    }

    /**
     * Parameterized test that covers all normal (non‑exceptional) scenarios
     * described in the JSON input under the group {@code getDefaultClassNameByAnnonation}.
     *
     * The test uses a Mockito spy to stub {@link PropertySetter#getAnnotation}
     * so that we can precisely control the returned {@link DefaultClass}
     * annotation (or lack thereof) for each combination of inputs.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideNormalCases")
    void testGetDefaultClassNameByAnnonation_normal(String name, Method relevantMethod, Class<?> expectedClass, String description) throws Exception {
        // Spy the real setter so we can stub the protected generic getAnnotation method
        PropertySetter spySetter = Mockito.spy(setter);
        // Configure the stub according to the expected outcome
        if (expectedClass != null) {
            // Create a mock DefaultClass whose value() returns the expected class
            DefaultClass mockAnnotation = Mockito.mock(DefaultClass.class);
            // The cast silences the generic type mismatch in Mockito's thenReturn
            Mockito.when(mockAnnotation.value()).thenReturn((Class) expectedClass);
            Mockito.doReturn(mockAnnotation).when(spySetter).getAnnotation(eq(name), eq(DefaultClass.class), eq(relevantMethod));
        } else {
            // No annotation should be found
            Mockito.doReturn(null).when(spySetter).getAnnotation(eq(name), eq(DefaultClass.class), eq(relevantMethod));
        }
        // Exercise the focal method
        Class<?> actual = spySetter.getDefaultClassNameByAnnonation(name, relevantMethod);
        // Verify the result matches the expectation
        assertEquals(expectedClass, actual, () -> "Failed case: " + description);
    }

    /**
     * Parameterized test that verifies the focal method propagates exceptions
     * thrown by {@link PropertySetter#getAnnotation}.
     *
     * The JSON group {@code getDefaultClassNameByAnnonation_exceptions} defines
     * four distinct exception scenarios. For each we configure the spy to throw
     * the specified exception and assert that it propagates unchanged.
     */
    @ParameterizedTest(name = "{index}: {2}")
    @MethodSource("provideExceptionCases")
    void testGetDefaultClassNameByAnnonation_exceptions(String name, Method relevantMethod, Class<? extends Throwable> expectedException, String description) throws Exception {
        PropertySetter spySetter = Mockito.spy(setter);
        if (RuntimeException.class.equals(expectedException)) {
            // Create a mock annotation whose value() throws RuntimeException
            DefaultClass faultyAnnotation = Mockito.mock(DefaultClass.class);
            Mockito.when(faultyAnnotation.value()).thenThrow(new RuntimeException("faulty annotation"));
            Mockito.doReturn(faultyAnnotation).when(spySetter).getAnnotation(eq(name), eq(DefaultClass.class), eq(relevantMethod));
        } else {
            // Stub getAnnotation to throw the required exception for this case
            Mockito.doThrow(expectedException.getDeclaredConstructor().newInstance()).when(spySetter).getAnnotation(eq(name), eq(DefaultClass.class), eq(relevantMethod));
        }
        // The focal method should let the exception bubble up
        assertThrows(expectedException, () -> spySetter.getDefaultClassNameByAnnonation(name, relevantMethod), () -> "Failed case: " + description);
    }
}
