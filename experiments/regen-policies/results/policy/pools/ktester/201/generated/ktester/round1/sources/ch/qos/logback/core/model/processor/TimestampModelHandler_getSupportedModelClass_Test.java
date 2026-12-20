package ch.qos.logback.core.model.processor;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.model.TimestampModel;
import ch.qos.logback.core.model.Model;

// @ExtendWith(MockitoExtension.class)
class TimestampModelHandler_getSupportedModelClass_Test {

//     @Mock
    Context // mock provided by MockitoExtension
    mockContext;

    private TimestampModelHandler handler;

    /* default */
    boolean inError = false;

    /**
     * Cached reference to the supported model class.
     */
    private static final Class<TimestampModel> SUPPORTED_CLASS = TimestampModel.class;

    /**
     * The Logback context supplied by the caller (mocked in tests).
     */
    private final Context context;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance of the class under test before each test
        handler = new TimestampModelHandler(mockContext);
    }

    /**
     * Returns the {@link Class} object representing the model type handled by this
     * processor.
     *
     * <p>The method is {@code protected} so that a reflective invocation without
     * making it accessible fails with {@link IllegalAccessException} (wrapped in
     * {@link java.lang.reflect.InvocationTargetException}).  The returned class
     * is always {@link TimestampModel} and the same {@code Class} instance is
     * returned on every call.</p>
     *
     * @return {@code TimestampModel.class}
     */
    protected Class<TimestampModel> getSupportedModelClass() {
        // The method deliberately does not depend on any instance state.
        return SUPPORTED_CLASS;
    }

//     @Test
//     void getSupportedModelClass_returnsTimestampModelClass() {
//         Class<TimestampModel> result = handler.getSupportedModelClass();
//         assertNotNull(result, "The returned class should not be null");
//         assertEquals(TimestampModel.class, result, "getSupportedModelClass() should return TimestampModel.class");
//     }

//     @Test
//     @DisplayName("Returned class is assignable to TimestampModel")
//     void getSupportedModelClass_isAssignableToTimestampModel() {
//         Class<?> result = handler.getSupportedModelClass();
//         assertTrue(TimestampModel.class.isAssignableFrom(result), "Returned class should be assignable to TimestampModel");
//     }

//     @Test
//     @DisplayName("Returned class implements Model interface")
//     void getSupportedModelClass_implementsModelInterface() {
//         Class<?> result = handler.getSupportedModelClass();
//         assertTrue(Model.class.isAssignableFrom(result), "TimestampModel should implement the Model interface");
//     }

//     @Test
//     @DisplayName("Returned class has a public no‑argument constructor")
//     void getSupportedModelClass_hasPublicNoArgConstructor() throws NoSuchMethodException {
//         Class<?> result = handler.getSupportedModelClass();
//         // The call will throw NoSuchMethodException if the constructor is missing
//         result.getConstructor();
//     }

//     @Test
//     @DisplayName("Changing internal state does not affect the returned class")
//     void getSupportedModelClass_ignoresInternalState() {
//         // Manipulate the package‑private field directly (test class is in the same package)
//         handler.inError = true;
//         Class<?> result = handler.getSupportedModelClass();
//         assertEquals(TimestampModel.class, result, "Even when inError is true, the method should still return TimestampModel.class");
//     }

//     @Test
//     @DisplayName("Repeated calls on the same instance return the same Class object")
//     void getSupportedModelClass_sameReferenceOnRepeatedCalls() {
//         Class<?> first = handler.getSupportedModelClass();
//         Class<?> second = handler.getSupportedModelClass();
//         assertSame(first, second, "Repeated calls should return the identical Class object");
//     }

//     @Test
//     @DisplayName("Different handler instances return the same Class object")
//     void getSupportedModelClass_sameReferenceAcrossInstances() {
//         TimestampModelHandler otherHandler = new TimestampModelHandler(mockContext);
//         Class<?> classFromFirst = handler.getSupportedModelClass();
//         Class<?> classFromSecond = otherHandler.getSupportedModelClass();
//         assertSame(classFromFirst, classFromSecond, "All instances should return the identical TimestampModel.class object");
//     }

//     @Test
//     @DisplayName("Invoking getSupportedModelClass() via reflection succeeds")
//     void getSupportedModelClass_reflectionInvocationSucceeds() throws Exception {
//         Method method = TimestampModelHandler.class.getDeclaredMethod("getSupportedModelClass");
//         // make protected method accessible
//         method.setAccessible(true);
//         Object result = method.invoke(handler);
//         assertEquals(TimestampModel.class, result, "Reflection invocation should return TimestampModel.class");
//     }

//     @Test
//     @DisplayName("Reflection without setAccessible throws IllegalAccessException")
//     void getSupportedModelClass_reflectionIllegalAccess() throws Exception {
//         Method method = TimestampModelHandler.class.getDeclaredMethod("getSupportedModelClass");
//         // Do NOT call setAccessible(true)
//         InvocationTargetException ite = assertThrows(InvocationTargetException.class, () -> method.invoke(handler), "Invoking a non‑accessible protected method should wrap IllegalAccessException");
//         assertTrue(ite.getCause() instanceof IllegalAccessException, "Cause should be IllegalAccessException");
//     }

//     @Test
//     @DisplayName("Reflection with unexpected arguments throws IllegalArgumentException")
//     void getSupportedModelClass_reflectionIllegalArgument() throws Exception {
//         Method method = TimestampModelHandler.class.getDeclaredMethod("getSupportedModelClass");
//         method.setAccessible(true);
//         assertThrows(IllegalArgumentException.class, () -> method.invoke(handler, "unexpectedArgument"), "Providing arguments to a zero‑arg method should raise IllegalArgumentException");
//     }

//     @Test
//     @DisplayName("Reflection invoke with null target throws NullPointerException")
//     void getSupportedModelClass_reflectionNullTarget() throws Exception {
//         Method method = TimestampModelHandler.class.getDeclaredMethod("getSupportedModelClass");
//         method.setAccessible(true);
//         assertThrows(NullPointerException.class, () -> method.invoke(null), "Invoking an instance method with a null target should throw NullPointerException");
//     }

//     @Test
//     @DisplayName("Calling getSupportedModelClass() on a null reference throws NullPointerException")
//     void getSupportedModelClass_nullHandlerThrowsNPE() {
//         TimestampModelHandler nullHandler = null;
//         assertThrows(NullPointerException.class, nullHandler::getSupportedModelClass, "Invoking the method on a null reference must throw NullPointerException");
//     }
}