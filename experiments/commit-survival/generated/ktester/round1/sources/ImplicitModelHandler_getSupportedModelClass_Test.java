package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.joran.util.beans.BeanDescriptionCache;
import ch.qos.logback.core.model.ImplicitModel;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.model.Model;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.lang.reflect.Modifier;
import java.util.stream.Stream;
import org.junit.jupiter.params.provider.Arguments;

@ExtendWith(MockitoExtension.class)
class ImplicitModelHandler_getSupportedModelClass_Test {

    @Mock
    private Context mockContext;

    private BeanDescriptionCache beanDescriptionCache;

    private TestableImplicitModelHandler handler;

    /**
     * A thin subclass that exposes the protected {@code getSupportedModelClass}
     * method as public for testing purposes.
     */
    private static class TestableImplicitModelHandler extends ImplicitModelHandler {

        TestableImplicitModelHandler(Context context, BeanDescriptionCache cache) {
            super(context, cache);
        }

        /**
         * Delegates to the protected method in the superclass.
         */
        public Class<? extends ImplicitModel> getSupportedModelClassPublic() {
            return super.getSupportedModelClass();
        }
    }

    /**
     * Functional interface used for lambda‑based assertions.
     */
    @FunctionalInterface
    private interface AssertionLogic {

        void assertOn(Class<? extends ImplicitModel> clazz);
    }

    @BeforeEach
    void setupBeforeEach() {
        // BeanDescriptionCache requires a Context instance; we can safely pass the mocked one.
        beanDescriptionCache = new BeanDescriptionCache(mockContext);
        handler = new TestableImplicitModelHandler(mockContext, beanDescriptionCache);
    }

    /**
     * Supplies the assertions for the parameterised test above.
     */
    private static Stream<Arguments> additionalAssertions() {
        return Stream.of(Arguments.of("Exact class is ImplicitModel", (AssertionLogic) c -> assertEquals(ImplicitModel.class, c)), Arguments.of("Class is assignable to ImplicitModel", (AssertionLogic) c -> assertTrue(ImplicitModel.class.isAssignableFrom(c))), Arguments.of("Class is not null", (AssertionLogic) c -> assertNotNull(c)), Arguments.of("Two calls return same instance", (AssertionLogic) c -> {
            Class<? extends ImplicitModel> second = new TestableImplicitModelHandler(null, null).getSupportedModelClassPublic();
            assertSame(c, second);
        }), Arguments.of("Package name matches expected", (AssertionLogic) c -> assertEquals("ch.qos.logback.core.model", c.getPackage().getName())), Arguments.of("Simple name is 'ImplicitModel'", (AssertionLogic) c -> assertEquals("ImplicitModel", c.getSimpleName())), Arguments.of("Implements Model interface", (AssertionLogic) c -> assertTrue(Model.class.isAssignableFrom(c))), Arguments.of("Is not an interface", (AssertionLogic) c -> assertFalse(c.isInterface())), Arguments.of("Is not abstract", (AssertionLogic) c -> assertFalse(Modifier.isAbstract(c.getModifiers()))));
    }

    @Test
    void getSupportedModelClass_returnsImplicitModelClass() {
        // WHEN
        Class<? extends ImplicitModel> result = handler.getSupportedModelClassPublic();
        // THEN
        assertNotNull(result, "The returned class should not be null");
        assertEquals(ImplicitModel.class, result, "getSupportedModelClass() should return ImplicitModel.class");
    }

    @Test
    @DisplayName("getSupportedModelClass returns the exact ImplicitModel class")
    void getSupportedModelClass_returnsExactClass() {
        // WHEN
        Class<? extends ImplicitModel> result = handler.getSupportedModelClassPublic();
        // THEN
        assertNotNull(result, "The returned class should not be null");
        assertEquals(ImplicitModel.class, result, "getSupportedModelClass() should return ImplicitModel.class");
    }

    @Test
    @DisplayName("Returned class is assignable to ImplicitModel")
    void getSupportedModelClass_isAssignableToImplicitModel() {
        // WHEN
        Class<? extends ImplicitModel> result = handler.getSupportedModelClassPublic();
        // THEN
        assertTrue(ImplicitModel.class.isAssignableFrom(result), "Returned class must be assignable to ImplicitModel");
    }

    @Test
    @DisplayName("Returned class is not null")
    void getSupportedModelClass_isNotNull() {
        // WHEN
        Class<? extends ImplicitModel> result = handler.getSupportedModelClassPublic();
        // THEN
        assertNotNull(result, "Returned class must not be null");
    }

    @Test
    @DisplayName("Two consecutive calls return the identical Class object")
    void getSupportedModelClass_sameInstanceOnRepeatedCalls() {
        Class<? extends ImplicitModel> first = handler.getSupportedModelClassPublic();
        Class<? extends ImplicitModel> second = handler.getSupportedModelClassPublic();
        assertSame(first, second, "Repeated invocations should return the same Class instance (reference equality)");
    }

    @Test
    @DisplayName("Returned class belongs to the expected package")
    void getSupportedModelClass_correctPackage() {
        Class<? extends ImplicitModel> result = handler.getSupportedModelClassPublic();
        assertEquals("ch.qos.logback.core.model", result.getPackage().getName(), "Package name should be 'ch.qos.logback.core.model'");
    }

    @Test
    @DisplayName("Returned class has the expected simple name")
    void getSupportedModelClass_correctSimpleName() {
        Class<? extends ImplicitModel> result = handler.getSupportedModelClassPublic();
        assertEquals("ImplicitModel", result.getSimpleName(), "Simple name of the class should be 'ImplicitModel'");
    }

    @Test
    @DisplayName("Returned class implements the Model interface")
    void getSupportedModelClass_implementsModelInterface() {
        Class<? extends ImplicitModel> result = handler.getSupportedModelClassPublic();
        assertTrue(Model.class.isAssignableFrom(result), "Returned class must implement the Model interface");
    }

    @Test
    @DisplayName("Returned class is not an interface")
    void getSupportedModelClass_isNotInterface() {
        Class<? extends ImplicitModel> result = handler.getSupportedModelClassPublic();
        assertFalse(result.isInterface(), "Returned class should not be an interface");
    }

    @Test
    @DisplayName("Returned class is not abstract")
    void getSupportedModelClass_isNotAbstract() {
        Class<? extends ImplicitModel> result = handler.getSupportedModelClassPublic();
        assertFalse(Modifier.isAbstract(result.getModifiers()), "Returned class should not be abstract");
    }

    @ParameterizedTest(name = "{index} => {0}")
    @MethodSource("additionalAssertions")
    @DisplayName("Parameterized verification of getSupportedModelClass properties")
    void parameterizedVerification(String description, AssertionLogic logic) {
        Class<? extends ImplicitModel> result = handler.getSupportedModelClassPublic();
        logic.assertOn(result);
    }
}
