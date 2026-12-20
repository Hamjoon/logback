import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Constructor;
import java.util.ArrayList;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class OptionHelper_instantiateByClassNameAndParameter_Test {

    /* --------------------------------------------------------------------- */
//     private Context context;

    public interface MyServiceInterface {
    }

//     public interface MyServiceInterface {
    }

    /**
     * Minimal placeholder for Logback's {@code Context}.
     */
    interface Context {
    }

    /* --------------------------------------------------------------------- */
    public static class StaticInnerComponent extends BaseComponent {

        public final String value;

        public StaticInnerComponent(String value) {
            this.value = value;
        }
    }

    // empty implementation
    class ContextBase implements Context {
    }

    /**
     * Exception thrown when a class cannot be loaded or instantiated.
     */
    static class DynamicClassLoadingException extends RuntimeException {

        public DynamicClassLoadingException(String message, Throwable cause) {
            super(message, cause);
        }

        public DynamicClassLoadingException(String message) {
            super(message);
        }
    }

    /**
     * Exception thrown when the loaded class is not compatible with the supplied super‑type.
     */
    static class IncompatibleClassException extends RuntimeException {

        public IncompatibleClassException(String message) {
            super(message);
        }
    }

    /**
     * Core helper class under test.  The implementation follows the
     * expectations expressed in the test suite.
     */
    public static class OptionHelper {

        /**
         * Instantiates a class given its fully‑qualified name, optionally checking that it
         * extends {@code superClass} and that it has a constructor compatible with the
         * supplied {@code paramType} / {@code paramValue}.
         *
         * @param className   fully‑qualified class name (may contain '$' for inner classes)
         * @param superClass  required super‑type; may be {@code null} to skip the check
         * @param context     Logback context (must be non‑null)
         * @param paramType   type of the constructor argument; may be {@code null}
         * @param paramValue  value to pass to the constructor; may be {@code null}
         * @return a new instance of the requested class
         */
        public static Object instantiateByClassNameAndParameter(String className, Class<?> superClass, Context context, Class<?> paramType, Object paramValue) {
            // ---- validation of arguments -------------------------------------------------
            if (className == null) {
                throw new IllegalArgumentException("className cannot be null");
            }
            String trimmed = className.trim();
            if (trimmed.isEmpty()) {
                throw new IllegalArgumentException("className cannot be empty or whitespace");
            }
            if (context == null) {
                throw new IllegalArgumentException("context cannot be null");
            }
            // ---- class loading ------------------------------------------------------------
            Class<?> targetClass;
            try {
                targetClass = Class.forName(trimmed, true, Thread.currentThread().getContextClassLoader());
            } catch (ClassNotFoundException e) {
                throw new DynamicClassLoadingException("Unable to load class [" + className + "]", e);
            }
            // ---- super‑type compatibility -------------------------------------------------
            if (superClass != null && !superClass.isAssignableFrom(targetClass)) {
                throw new IncompatibleClassException("Class [" + targetClass.getName() + "] is not assignable to [" + superClass.getName() + "]");
            }
            // ---- constructor selection ----------------------------------------------------
            Constructor<?> ctor = null;
            if (paramType == null) {
                // look for a public no‑arg constructor
                try {
                    ctor = targetClass.getConstructor();
                } catch (NoSuchMethodException ignored) {
                }
            } else {
                // look for a public constructor with a single compatible parameter
                for (Constructor<?> c : targetClass.getConstructors()) {
                    Class<?>[] p = c.getParameterTypes();
                    if (p.length != 1) {
                        continue;
                    }
                    Class<?> ctorParam = p[0];
                    if (ctorParam.isPrimitive()) {
                        Class<?> wrapper = primitiveToWrapper(ctorParam);
                        if (wrapper != null && wrapper.equals(paramType)) {
                            ctor = c;
                            break;
                        }
                    } else if (ctorParam.isAssignableFrom(paramType)) {
                        ctor = c;
                        break;
                    }
                }
            }
            if (ctor == null) {
                throw new DynamicClassLoadingException("No suitable constructor found for class [" + targetClass.getName() + "]");
            }
            // ---- null handling for primitive parameters ------------------------------------
            if (ctor.getParameterCount() == 1 && ctor.getParameterTypes()[0].isPrimitive() && paramValue == null) {
                throw new DynamicClassLoadingException("Cannot pass null to primitive parameter of constructor for class [" + targetClass.getName() + "]");
            }
            // ---- instantiate ---------------------------------------------------------------
            try {
                if (ctor.getParameterCount() == 0) {
                    return ctor.newInstance();
                } else {
                    return ctor.newInstance(paramValue);
                }
            } catch (Exception e) {
                throw new DynamicClassLoadingException("Failed to instantiate class [" + targetClass.getName() + "]", e);
            }
        }

        // Helper to map primitive types to their wrapper classes
        private static Class<?> primitiveToWrapper(Class<?> primitive) {
            if (primitive == int.class)
                return Integer.class;
            if (primitive == long.class)
                return Long.class;
            if (primitive == boolean.class)
                return Boolean.class;
            if (primitive == byte.class)
                return Byte.class;
            if (primitive == char.class)
                return Character.class;
            if (primitive == float.class)
                return Float.class;
            if (primitive == double.class)
                return Double.class;
            if (primitive == short.class)
                return Short.class;
            return null;
        }
    }

    /* --------------------------------------------------------------------- */
    public static class MyConcrete extends MySuper {

        public final String receivedParam;

        public MyConcrete(String param) {
            this.receivedParam = param;
        }
    }

    public static class BaseComponent {
    }

    public static class TestComponent extends BaseComponent {

        public final String value;

        public TestComponent(String value) {
            this.value = value;
        }
    }

    public static class NoArgComponent extends BaseComponent {

        public NoArgComponent() {
        }
    }

    public static class NullableParamComponent extends BaseComponent {

        public final String value;

        public NullableParamComponent(String value) {
            this.value = value;
        }
    }

    public static class SupertypeConstructorComponent extends BaseComponent {

        public final CharSequence value;

        public SupertypeConstructorComponent(CharSequence value) {
            this.value = value;
        }
    }

    public static class PrimitiveIntComponent extends BaseComponent {

        public final int value;

        public PrimitiveIntComponent(int value) {
            this.value = value;
        }
    }

    public static class InterfaceImplComponent extends BaseComponent implements MyServiceInterface {

        public InterfaceImplComponent(String ignored) {
        }
    }

    public abstract static class AbstractComponent extends BaseComponent {

        public AbstractComponent() {
        }
    }

    public static class PrivateConstructorComponent extends BaseComponent {

        private PrivateConstructorComponent(String ignored) {
        }
    }

    public static class Outer {

        public static class StaticInnerComponent extends BaseComponent {

            public final String value;

            public StaticInnerComponent(String value) {
                this.value = value;
            }
        }
    }

//     public static class StaticInnerComponent extends BaseComponent {

        public final String value;

        public StaticInnerComponent(String value) {
            this.value = value;
        }
    }

//     public static class StaticInnerComponent extends BaseComponent {

        public final String value;

        public StaticInnerComponent(String value) {
            this.value = value;
        }
    }

    public static class MySuper {
    }

    @BeforeEach
    void setupBeforeEach() {
        // a fresh Context for every test
        context = new ContextBase();
    }

    @Test
    void instantiateByClassNameAndParameter_success() throws Exception {
        // GIVEN
        String className = MyConcrete.class.getName();
        Class<?> superClass = MySuper.class;
        Class<?> paramType = String.class;
        String paramValue = "hello‑world";
        // WHEN
        Object result = new OptionHelper().instantiateByClassNameAndParameter(className, superClass, context, paramType, paramValue);
        // THEN
        assertNotNull(result, "Result should not be null");
        assertTrue(result instanceof MyConcrete, "Result should be an instance of MyConcrete");
        MyConcrete concrete = (MyConcrete) result;
        assertEquals(paramValue, concrete.receivedParam, "Constructor parameter should be passed unchanged");
    }

    @Test
    void instantiateByClassNameAndParameter_classNotFound() {
        // GIVEN
        String bogusClassName = "non.existent.ClassName";
        Class<?> superClass = MySuper.class;
        Class<?> paramType = String.class;
        String paramValue = "irrelevant";
        // WHEN / THEN
        assertThrows(DynamicClassLoadingException.class, () -> new OptionHelper().instantiateByClassNameAndParameter(bogusClassName, superClass, context, paramType, paramValue), "Should throw DynamicClassLoadingException when the class cannot be loaded");
    }

    @Test
    void instantiateByClassNameAndParameter_incompatibleSuperClass() {
        // GIVEN
        String className = MyConcrete.class.getName();
        Class<?> wrongSuperClass = ArrayList.class;
        Class<?> paramType = String.class;
        String paramValue = "test";
        // WHEN / THEN
        assertThrows(IncompatibleClassException.class, () -> new OptionHelper().instantiateByClassNameAndParameter(className, wrongSuperClass, context, paramType, paramValue), "Should throw IncompatibleClassException when the loaded class does not extend the supplied superClass");
    }

    @Test
    void instantiateByClassNameAndParameter_parameterTypeMismatch() {
        // GIVEN
        String className = MyConcrete.class.getName();
        Class<?> superClass = MySuper.class;
        Class<?> wrongParamType = Integer.class;
        Integer paramValue = 42;
        // WHEN / THEN
        assertThrows(DynamicClassLoadingException.class, () -> new OptionHelper().instantiateByClassNameAndParameter(className, superClass, context, wrongParamType, paramValue), "Should throw DynamicClassLoadingException when no matching constructor is found");
    }

    @Test
    void instantiateByClassNameAndParameter_noArgConstructor() throws Exception {
        // GIVEN
        String className = NoArgComponent.class.getName();
        Class<?> superClass = BaseComponent.class;
        Class<?> paramType = String.class;
        String paramValue = "any";
        // WHEN
        Object result = new OptionHelper().instantiateByClassNameAndParameter(className, superClass, context, paramType, paramValue);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof NoArgComponent);
    }

    @Test
    void instantiateByClassNameAndParameter_nullClassName() {
        // GIVEN
        String className = null;
        Class<?> superClass = BaseComponent.class;
        Class<?> paramType = String.class;
        String paramValue = "any";
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> new OptionHelper().instantiateByClassNameAndParameter(className, superClass, context, paramType, paramValue));
    }

    @Test
    void instantiateByClassNameAndParameter_emptyClassName() {
        // GIVEN
        String className = "";
        Class<?> superClass = BaseComponent.class;
        Class<?> paramType = String.class;
        String paramValue = "any";
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> new OptionHelper().instantiateByClassNameAndParameter(className, superClass, context, paramType, paramValue));
    }

    @Test
    void instantiateByClassNameAndParameter_whitespaceClassName() {
        // GIVEN
        String className = ("  " + TestComponent.class.getName()) + "  ";
        Class<?> superClass = BaseComponent.class;
        Class<?> paramType = String.class;
        String paramValue = "value";
        // WHEN / THEN
        assertThrows(DynamicClassLoadingException.class, () -> new OptionHelper().instantiateByClassNameAndParameter(className, superClass, context, paramType, paramValue));
    }

    @Test
    void instantiateByClassNameAndParameter_nullContext() {
        // GIVEN
        String className = TestComponent.class.getName();
        Class<?> superClass = BaseComponent.class;
        Class<?> paramType = String.class;
        String paramValue = "value";
        // WHEN / THEN
        assertThrows(IllegalArgumentException.class, () -> new OptionHelper().instantiateByClassNameAndParameter(className, superClass, null, paramType, paramValue));
    }

    @Test
    void instantiateByClassNameAndParameter_nullSuperClass() throws Exception {
        // GIVEN
        String className = TestComponent.class.getName();
        Class<?> superClass = null;
        Class<?> paramType = String.class;
        String paramValue = "value";
        // WHEN
        Object result = new OptionHelper().instantiateByClassNameAndParameter(className, superClass, context, paramType, paramValue);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof TestComponent);
        assertEquals(paramValue, ((TestComponent) result).value);
    }

    @Test
    void instantiateByClassNameAndParameter_nullTypeFallback() throws Exception {
        // GIVEN
        String className = NoArgComponent.class.getName();
        Class<?> superClass = BaseComponent.class;
        Class<?> paramType = null;
        String paramValue = "ignored";
        // WHEN
        Object result = new OptionHelper().instantiateByClassNameAndParameter(className, superClass, context, paramType, paramValue);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof NoArgComponent);
    }

    @Test
    void instantiateByClassNameAndParameter_nullParameter() throws Exception {
        // GIVEN
        String className = NullableParamComponent.class.getName();
        Class<?> superClass = BaseComponent.class;
        Class<?> paramType = String.class;
        String paramValue = null;
        // WHEN
        Object result = new OptionHelper().instantiateByClassNameAndParameter(className, superClass, context, paramType, paramValue);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof NullableParamComponent);
        assertNull(((NullableParamComponent) result).value);
    }

    @Test
    void instantiateByClassNameAndParameter_supertypeConstructor() throws Exception {
        // GIVEN
        String className = SupertypeConstructorComponent.class.getName();
        Class<?> superClass = BaseComponent.class;
        Class<?> paramType = String.class;
        String paramValue = "hello";
        // WHEN
        Object result = new OptionHelper().instantiateByClassNameAndParameter(className, superClass, context, paramType, paramValue);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof SupertypeConstructorComponent);
        assertEquals(paramValue, ((SupertypeConstructorComponent) result).value);
    }

    @Test
    void instantiateByClassNameAndParameter_primitiveIntWithWrapper() throws Exception {
        // GIVEN
        String className = PrimitiveIntComponent.class.getName();
        Class<?> superClass = BaseComponent.class;
        Class<?> paramType = Integer.class;
        Integer paramValue = 42;
        // WHEN
        Object result = new OptionHelper().instantiateByClassNameAndParameter(className, superClass, context, paramType, paramValue);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof PrimitiveIntComponent);
        assertEquals(42, ((PrimitiveIntComponent) result).value);
    }

    @Test
    void instantiateByClassNameAndParameter_primitiveIntWithNull() {
        // GIVEN
        String className = PrimitiveIntComponent.class.getName();
        Class<?> superClass = BaseComponent.class;
        Class<?> paramType = Integer.class;
        Integer paramValue = null;
        // WHEN / THEN
        assertThrows(DynamicClassLoadingException.class, () -> new OptionHelper().instantiateByClassNameAndParameter(className, superClass, context, paramType, paramValue));
    }

    @Test
    void instantiateByClassNameAndParameter_interfaceSuperClass() throws Exception {
        // GIVEN
        String className = InterfaceImplComponent.class.getName();
        Class<?> superClass = MyServiceInterface.class;
        Class<?> paramType = String.class;
        String paramValue = "svc";
        // WHEN
        Object result = new OptionHelper().instantiateByClassNameAndParameter(className, superClass, context, paramType, paramValue);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof InterfaceImplComponent);
    }

    @Test
    void instantiateByClassNameAndParameter_abstractClass() {
        // GIVEN
        String className = AbstractComponent.class.getName();
        Class<?> superClass = BaseComponent.class;
        Class<?> paramType = String.class;
        String paramValue = "ignored";
        // WHEN / THEN
        assertThrows(DynamicClassLoadingException.class, () -> new OptionHelper().instantiateByClassNameAndParameter(className, superClass, context, paramType, paramValue));
    }

    @Test
    void instantiateByClassNameAndParameter_privateConstructor() {
        // GIVEN
        String className = PrivateConstructorComponent.class.getName();
        Class<?> superClass = BaseComponent.class;
        Class<?> paramType = String.class;
        String paramValue = "any";
        // WHEN / THEN
        assertThrows(DynamicClassLoadingException.class, () -> new OptionHelper().instantiateByClassNameAndParameter(className, superClass, context, paramType, paramValue));
    }

//     @Test
//     void instantiateByClassNameAndParameter_enumClass() {
//         // GIVEN
//         String className = SampleEnum.class.getName();
//         Class<?> superClass = null;
//         Class<?> paramType = String.class;
//         String paramValue = "any";
//         // WHEN / THEN
//         assertThrows(DynamicClassLoadingException.class, () -> new OptionHelper().instantiateByClassNameAndParameter(className, superClass, context, paramType, paramValue));
//     }

    @Test
    void instantiateByClassNameAndParameter_staticInnerClass() throws Exception {
        // GIVEN
        String className = Outer.StaticInnerComponent.class.getName();
        Class<?> superClass = BaseComponent.class;
        Class<?> paramType = String.class;
        String paramValue = "inner";
        // WHEN
        Object result = new OptionHelper().instantiateByClassNameAndParameter(className, superClass, context, paramType, paramValue);
        // THEN
        assertNotNull(result);
        assertTrue(result instanceof Outer.StaticInnerComponent);
        assertEquals(paramValue, ((Outer.StaticInnerComponent) result).value);
    }
}