package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.joran.spi.DefaultClass;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import org.junit.jupiter.api.*;
import java.lang.reflect.Method;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.function.Executable;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.annotation.*;

@ExtendWith(MockitoExtension.class)
class PropertySetter_getAnnotation_Test {

    private static Context context;

    private PropertySetter setter;

    /**
     * Simple test component used to obtain a {@link Method} that is annotated
     * with {@link DefaultClass}. The method does not need to do anything – it
     * only serves as a carrier for the annotation.
     */
    static class TestComponent {

        @DefaultClass(SampleImpl.class)
        public void annotatedMethod() {
            // no‑op
        }
    }

    /**
     * Dummy implementation class referenced by the {@link DefaultClass}
     * annotation above. Its actual type is irrelevant for the test; we only
     * need a concrete class to satisfy the annotation's {@code value()}.
     */
    static class SampleImpl {
    }

    /**
     * Helper class containing a method annotated with {@link Deprecated}
     * used in the generic‑type test above.
     */
    static class DeprecatedMethodHolder {

        @Deprecated
        public void someMethod() {
        }
    }

    /**
     * Simple class containing methods with different annotation
     * configurations. The methods are never executed – they only serve as
     * carriers for the annotations.
     */
    private static class TestClass {

        // This method is required by the two tests that deliberately pass a
        // null annotation class or a non‑annotation class. It does not need any
        // annotation itself.
        public void annotatedMethod() {
        }

        public void noAnnotationMethod() {
        }
    }

    @BeforeAll
    static void setupBeforeAll() {
        // a shared Context for the whole test suite
        context = new ContextBase();
    }

    @BeforeEach
    void setupBeforeEach() {
        // PropertySetter needs a BeanDescriptionCache and a target object.
        // The target object can be any instance because the method under test
        // does not use it.
        BeanDescriptionCache cache = new BeanDescriptionCache(context);
        setter = new PropertySetter(cache, new Object());
        // PropertySetter extends ContextAwareBase, therefore we must set the
        // context before invoking any of its methods.
        setter.setContext(context);
    }

    @Test
    void getAnnotation_returnsAnnotationWhenMethodIsNotNull() throws NoSuchMethodException {
        // Obtain the method that carries the @DefaultClass annotation.
        Method method = TestComponent.class.getMethod("annotatedMethod");
        // Invoke the package‑private getAnnotation method.
        DefaultClass annotation = setter.getAnnotation("anyName", DefaultClass.class, method);
        assertNotNull(annotation, "Annotation should be returned when method is not null");
        assertEquals(SampleImpl.class, annotation.value(), "The value() of the returned DefaultClass annotation should match the expected class");
    }

    @Test
    void getAnnotation_returnsNullWhenMethodIsNull() {
        // Pass a null Method reference – the implementation should simply
        // return null without throwing.
        DefaultClass annotation = setter.getAnnotation("anyName", DefaultClass.class, null);
        assertNull(annotation, "Annotation should be null when the supplied Method is null");
    }

    @Test
    void getAnnotation_isGenericAndWorksWithOtherAnnotationTypes() throws NoSuchMethodException {
        // Use a different built‑in annotation (e.g., Deprecated) to prove the
        // generic nature of the method.
        Method method = DeprecatedMethodHolder.class.getMethod("someMethod");
        Deprecated deprecated = setter.getAnnotation("unused", Deprecated.class, method);
        assertNotNull(deprecated, "Should retrieve the @Deprecated annotation");
    }

    @Test
    void getAnnotation_propagatesNullPointerExceptionWhenAnnotationClassIsNull() throws NoSuchMethodException {
        Method method = TestClass.class.getMethod("annotatedMethod");
        // According to the JDK contract, Method#getAnnotation(null) throws NPE.
        Executable invocation = () -> setter.getAnnotation("anyName", null, method);
        assertThrows(NullPointerException.class, invocation, "A null annotationClass should cause a NullPointerException to propagate");
    }

    @Test
    void getAnnotation_propagatesIllegalArgumentExceptionWhenAnnotationClassIsNotAnAnnotation() throws NoSuchMethodException {
        Method method = TestClass.class.getMethod("annotatedMethod");
        // String.class is not an annotation type → IllegalArgumentException.
        Executable invocation = () -> setter.getAnnotation("anyName", (Class) String.class, method);
        assertThrows(IllegalArgumentException.class, invocation, "A non‑annotation class should cause IllegalArgumentException to propagate");
    }
}
