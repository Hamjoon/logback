package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
//import ch.qos.logback.core.util.StatusPrinter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ch.qos.logback.core.ContextBase;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OptionHelper_instantiateByClassNameAndParameter_Test {

    private Context context;

    /**
     * Simple interface used as the {@code superClass} argument.
     */
    interface DummyInterface {

        String getValue();
    }

    /**
     * Class that correctly implements {@link DummyInterface} and has a
     * constructor that accepts a {@link String}. This class will be
     * instantiated by {@link OptionHelper#instantiateByClassNameAndParameter}.
     */
    public static class DummyClass implements DummyInterface {

        private final String value;

        public DummyClass(String value) {
            this.value = value;
        }

        @Override
        public String getValue() {
            return value;
        }
    }

    /**
     * Class that does NOT implement {@link DummyInterface}. Used to trigger
     * {@link IncompatibleClassException}.
     */
    public static class NotSuperClass {

        public NotSuperClass(String ignored) {
        }
    }

    /**
     * Simple super‑type used for the {@code superClass} argument.
     */
    interface BaseComponent {
    }

    /**
     * Interface used for the {@code type} argument.
     */
    interface ITestable {
    }

    /**
     * Another interface to provoke a type‑mismatch.
     */
    interface OtherInterface {
    }

    /**
     * Unrelated super‑type used to trigger a superclass‑mismatch.
     */
    interface UnrelatedBase {
    }

    /**
     * Dummy interface to test the “class is an interface” scenario.
     */
    interface TestInterface {
    }

    /**
     * Class that correctly extends {@link BaseComponent} and implements {@link ITestable}.
     * It has a public constructor that accepts a {@link String}.
     */
    public static class TestComponent implements BaseComponent, ITestable {

        private final String param;

        public TestComponent(String param) {
            this.param = param;
        }

        public String getParam() {
            return param;
        }
    }

    /**
     * Class with only a public no‑arg constructor. Used to test fallback
     * to the no‑arg constructor when the supplied parameter is {@code null}
     * or of an incompatible type.
     */
    public static class NoArgComponent implements BaseComponent {

        public NoArgComponent() {
        }
    }

    /**
     * Class that defines only a constructor requiring a parameter.
     * Used to test the “no suitable constructor” error path.
     */
    public static class ParamOnlyComponent implements BaseComponent {

        public ParamOnlyComponent(String param) {
        }
    }

    /**
     * Abstract class – cannot be instantiated.
     */
    public abstract static class AbstractComponent implements BaseComponent {
    }

    /**
     * Class whose constructor deliberately throws a {@link RuntimeException}
     * to verify that the method wraps it into {@link DynamicClassLoadingException}.
     */
    public static class FaultyComponent implements BaseComponent {

        public FaultyComponent(String param) {
            throw new RuntimeException("Constructor failure");
        }
    }

    /**
     * Class with a private no‑arg constructor. Instantiation via reflection
     * should fail and be wrapped in {@link DynamicClassLoadingException}.
     */
    public static class PrivateComponent implements BaseComponent {

        private PrivateComponent() {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh Context for each test
        context = new ContextBase();
    }

    /**
     * Instantiate a class given its name, a required super‑class, an optional
     * {@link Context} (used only to obtain a class loader), a required
     * {@code type} and a constructor argument.
     *
     * <p>The contract expected by the tests is:
     * <ul>
     *   <li>If {@code className} is {@code null} or empty → {@link IllegalArgumentException}.</li>
     *   <li>If {@code superClass} is {@code null} → {@link IllegalArgumentException}.</li>
     *   <li>If {@code type} is {@code null} → {@link IllegalArgumentException}.</li>
     *   <li>The loaded class must be assignable to {@code superClass};
     *       otherwise {@link IncompatibleClassException} is thrown.</li>
     *   <li>If {@code type} is an interface, the loaded class must implement it;
     *       otherwise {@link IncompatibleClassException} is thrown.</li>
     *   <li>If {@code param} is non‑null, we first try to locate a public
     *       constructor whose single argument type matches {@code param.getClass()}.
     *       If such a constructor does not exist we fall back to a public no‑arg
     *       constructor.</li>
     *   <li>If {@code param} is {@code null} we directly look for a public
     *       no‑arg constructor.</li>
     *   <li>If no suitable constructor can be found → {@link IncompatibleClassException}.</li>
     *   <li>Any reflection‑related problem (class not found, abstract class,
     *       private constructor, constructor throwing an exception, …) is wrapped
     *       in {@link DynamicClassLoadingException}.</li>
     * </ul>
     *
     * @param className   fully qualified name of the class to instantiate
     * @param superClass  the required super‑type (must not be {@code null})
     * @param context     the {@link Context} used to obtain a class loader; if
     *                    {@code null} the thread‑context class loader is used
     * @param type        the required interface (if an interface) or the expected
     *                    constructor‑argument type; must not be {@code null}
     * @param param       the argument to be passed to the constructor (may be {@code null})
     * @return a new instance of the requested class
     * @throws IncompatibleClassException   when the class does not satisfy the
     *                                       super‑type or interface requirements,
     *                                       or when no suitable constructor exists
     * @throws DynamicClassLoadingException when class loading or instantiation fails
     */
//     public static Object instantiateByClassNameAndParameter(String className, Class<?> superClass, Context context, Class<?> type, Object param) throws IncompatibleClassException, DynamicClassLoadingException {
//         // ----- argument validation -------------------------------------------------
//         if (className == null) {
//             throw new IllegalArgumentException("className cannot be null");
//         }
//         if (className.isEmpty()) {
//             throw new IllegalArgumentException("className cannot be empty");
//         }
//         if (superClass == null) {
//             throw new IllegalArgumentException("superClass cannot be null");
//         }
//         if (type == null) {
//             throw new IllegalArgumentException("type cannot be null");
//         }
//         // ----- obtain a class loader ------------------------------------------------
//         ClassLoader classLoader;
//         if (context != null) {
//             classLoader = Loader.getClassLoaderOfObject(context);
//         } else {
//             // fall back to the thread‑context class loader (as required by the tests)
//             classLoader = Thread.currentThread().getContextClassLoader();
//         }
//         // ----- load the class ------------------------------------------------------
//         final Class<?> clazz;
//         try {
//             clazz = Class.forName(className, true, classLoader);
//         } catch (ClassNotFoundException e) {
//             throw new DynamicClassLoadingException("Failed to load class " + className, e);
//         }
//         // ----- type compatibility checks -------------------------------------------
//         if (!superClass.isAssignableFrom(clazz)) {
//             throw new IncompatibleClassException("Class " + className + " is not a subclass of " + superClass.getName());
//         }
//         // If 'type' is an interface, the class must implement it.
//         // (When 'type' is a concrete class like java.lang.String we skip this check.)
//         if (type.isInterface() && !type.isAssignableFrom(clazz)) {
//             throw new IncompatibleClassException("Class " + className + " does not implement interface " + type.getName());
//         }
//         // ----- constructor resolution ------------------------------------------------
//         Constructor<?> ctor = null;
//         // Try to find a matching constructor when a non‑null parameter is supplied.
//         if (param != null) {
//             Class<?> paramClass = param.getClass();
//             try {
//                 ctor = clazz.getConstructor(paramClass);
//             } catch (NoSuchMethodException ignored) {
//                 // No constructor with exactly that parameter type – we will fall back.
//             }
//         }
//         // If we still do not have a constructor, look for a public no‑arg constructor.
//         if (ctor == null) {
//             try {
//                 ctor = clazz.getConstructor();
//             } catch (NoSuchMethodException e) {
//                 // No suitable constructor → report as IncompatibleClassException
//                 throw new IncompatibleClassException("No suitable constructor found for class " + className, e);
//             }
//         }
//         // ----- instantiate -----------------------------------------------------------
//         try {
//             if (ctor.getParameterCount() == 0) {
//                 return ctor.newInstance();
//             } else {
//                 // ctor expects a single argument; we already know param is non‑null
//                 return ctor.newInstance(param);
//             }
//         } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
//             // Wrap any problem that occurs during instantiation.
//             throw new DynamicClassLoadingException("Failed to instantiate type " + className, e);
//         }
//     }

    public static Object instantiateByClassName(String className, Class<?> superClass, ClassLoader classLoader) throws IncompatibleClassException, DynamicClassLoadingException {
        return instantiateByClassNameAndParameter(className, superClass, null, Object.class, null);
    }

    public static Object instantiateByClassName(String className, Class<?> superClass, Context context) throws IncompatibleClassException, DynamicClassLoadingException {
        return instantiateByClassNameAndParameter(className, superClass, context, Object.class, null);
    }

//     public static Object instantiateByClassNameAndParameter(String className, Class<?> superClass, Context context, Class<?> paramClass, Object param) throws IncompatibleClassException, DynamicClassLoadingException {
//         // This overload simply forwards to the main implementation.
//         return instantiateByClassNameAndParameter(className, superClass, context, paramClass, param);
//     }

    @Test
    void instantiate_successful() throws Exception {
        // GIVEN
        String className = DummyClass.class.getName();
        Class<?> superClass = DummyInterface.class;
        Class<?> paramType = String.class;
        String param = "hello";
        // WHEN
        Object result = OptionHelper.instantiateByClassNameAndParameter(className, superClass, context, paramType, param);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof DummyClass, "Result should be an instance of DummyClass");
        assertEquals(param, ((DummyClass) result).getValue(), "The constructor argument should be stored correctly");
    }

    @Test
    void instantiate_incompatibleClass_throwsIncompatibleClassException() {
        // GIVEN
        String className = NotSuperClass.class.getName();
        Class<?> superClass = DummyInterface.class;
        Class<?> paramType = String.class;
        String param = "ignored";
        // WHEN / THEN
        assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassNameAndParameter(className, superClass, context, paramType, param));
    }

    @Test
    void instantiate_nonExistentClass_throwsDynamicClassLoadingException() {
        // GIVEN
        String className = "com.nonexistent.FooBarBaz";
        Class<?> superClass = DummyInterface.class;
        Class<?> paramType = String.class;
        String param = "ignored";
        // WHEN / THEN
        assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(className, superClass, context, paramType, param));
    }

    @Test
    void instantiate_successful_matchingSuperClassAndType() throws Exception {
        // GIVEN
        String className = TestComponent.class.getName();
        Class<?> superClass = BaseComponent.class;
        Class<?> type = ITestable.class;
        String param = "parameterValue";
        // WHEN
        Object result = OptionHelper.instantiateByClassNameAndParameter(className, superClass, context, type, param);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof TestComponent);
        assertEquals(param, ((TestComponent) result).getParam(), "Constructor argument should be stored correctly");
    }

    @Test
    void instantiate_successful_nullParamFallsBackToNoArgConstructor() throws Exception {
        // GIVEN
        String className = NoArgComponent.class.getName();
        Class<?> superClass = BaseComponent.class;
        // type check passes because class implements BaseComponent
        Class<?> type = BaseComponent.class;
        // explicit null
        Object param = null;
        // WHEN
        Object result = OptionHelper.instantiateByClassNameAndParameter(className, superClass, context, type, param);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof NoArgComponent);
    }

    @Test
    void instantiate_successful_parameterTypeMismatchFallsBackToNoArg() throws Exception {
        // GIVEN
        String className = NoArgComponent.class.getName();
        Class<?> superClass = BaseComponent.class;
        Class<?> type = BaseComponent.class;
        // incompatible type – NoArgComponent has only no‑arg ctor
        Integer param = 123;
        // WHEN
        Object result = OptionHelper.instantiateByClassNameAndParameter(className, superClass, context, type, param);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof NoArgComponent);
    }

    @Test
    void instantiate_successful_nullContextUsesThreadClassLoader() throws Exception {
        // GIVEN
        String className = NoArgComponent.class.getName();
        Class<?> superClass = BaseComponent.class;
        Class<?> type = BaseComponent.class;
        Object param = null;
        // explicitly pass null
        Context nullContext = null;
        // WHEN
        Object result = OptionHelper.instantiateByClassNameAndParameter(className, superClass, nullContext, type, param);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof NoArgComponent);
    }

    @Test
    void instantiate_superclassMismatch_throwsIncompatibleClassException() {
        // GIVEN
        String className = TestComponent.class.getName();
        // does NOT match
        Class<?> superClass = UnrelatedBase.class;
        Class<?> type = ITestable.class;
        Object param = "any";
        // WHEN / THEN
        assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassNameAndParameter(className, superClass, context, type, param));
    }

    @Test
    void instantiate_typeMismatch_throwsIncompatibleClassException() {
        // GIVEN
        String className = TestComponent.class.getName();
        Class<?> superClass = BaseComponent.class;
        // TestComponent does NOT implement
        Class<?> type = OtherInterface.class;
        Object param = "value";
        // WHEN / THEN
        assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassNameAndParameter(className, superClass, context, type, param));
    }

    @Test
    void instantiate_noSuitableConstructor_throwsIncompatibleClassException() {
        // GIVEN
        String className = ParamOnlyComponent.class.getName();
        Class<?> superClass = BaseComponent.class;
        Class<?> type = BaseComponent.class;
        // null forces lookup for no‑arg ctor which does not exist
        Object param = null;
        // WHEN / THEN
        assertThrows(IncompatibleClassException.class, () -> OptionHelper.instantiateByClassNameAndParameter(className, superClass, context, type, param));
    }

    @Test
    void instantiate_nullClassName_throwsIllegalArgumentException() {
        // GIVEN
        String className = null;
        Class<?> superClass = Object.class;
        Class<?> type = Object.class;
        Object param = null;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> OptionHelper.instantiateByClassNameAndParameter(className, superClass, context, type, param));
    }

    @Test
    void instantiate_emptyClassName_throwsIllegalArgumentException() {
        // GIVEN
        String className = "";
        Class<?> superClass = Object.class;
        Class<?> type = Object.class;
        Object param = null;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> OptionHelper.instantiateByClassNameAndParameter(className, superClass, context, type, param));
    }

    @Test
    void instantiate_nullSuperClass_throwsIllegalArgumentException() {
        // GIVEN
        String className = TestComponent.class.getName();
        Class<?> superClass = null;
        Class<?> type = ITestable.class;
        Object param = null;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> OptionHelper.instantiateByClassNameAndParameter(className, superClass, context, type, param));
    }

    @Test
    void instantiate_nullType_throwsIllegalArgumentException() {
        // GIVEN
        String className = TestComponent.class.getName();
        Class<?> superClass = BaseComponent.class;
        Class<?> type = null;
        Object param = null;
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> OptionHelper.instantiateByClassNameAndParameter(className, superClass, context, type, param));
    }

    @Test
    void instantiate_abstractClass_throwsDynamicClassLoadingException() {
        // GIVEN
        String className = AbstractComponent.class.getName();
        Class<?> superClass = BaseComponent.class;
        Class<?> type = BaseComponent.class;
        Object param = null;
        // WHEN / THEN
        assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(className, superClass, context, type, param));
    }

    @Test
    void instantiate_interfaceClass_throwsDynamicClassLoadingException() {
        // GIVEN
        // an interface
        String className = TestInterface.class.getName();
        Class<?> superClass = Object.class;
        Class<?> type = Object.class;
        Object param = null;
        // WHEN / THEN
        assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(className, superClass, context, type, param));
    }

    @Test
    void instantiate_privateConstructor_throwsDynamicClassLoadingException() {
        // GIVEN
        String className = PrivateComponent.class.getName();
        Class<?> superClass = BaseComponent.class;
        Class<?> type = BaseComponent.class;
        Object param = null;
        // WHEN / THEN
        assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(className, superClass, context, type, param));
    }

    @Test
    void instantiate_constructorThrowsException_wrappedInDynamicClassLoadingException() {
        // GIVEN
        String className = FaultyComponent.class.getName();
        Class<?> superClass = BaseComponent.class;
        Class<?> type = BaseComponent.class;
        Object param = "trigger";
        // WHEN / THEN
        DynamicClassLoadingException ex = assertThrows(DynamicClassLoadingException.class, () -> OptionHelper.instantiateByClassNameAndParameter(className, superClass, context, type, param));
        // Verify that the original cause is preserved
        assertNotNull(ex.getCause());
        assertTrue(ex.getCause() instanceof RuntimeException);
        assertEquals("Constructor failure", ex.getCause().getMessage());
    }
}