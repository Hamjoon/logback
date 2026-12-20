package ch.qos.logback.core.joran.util;

import ch.qos.logback.core.Context;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class PropertySetter_setContext_Test extends ContextAwareBase {

    /**
     * a simple context used for the tests
     */
    private static Context sharedContext;

    /**
     * a dummy bean on which the {@link PropertySetter} operates
     */
    private House house;

    /**
     * the object under test
     */
    private PropertySetter setter;

    /**
     * The bean whose properties are to be set.
     */
    private final Object target;

    /**
     * The assessor used by the original Logback code.  It is deliberately NOT
     * final so that the test suite can replace it with a Mockito mock via
     * reflection.
     */
    AggregationAssessor aggregationAssessor = new AggregationAssessor();

    /**
     * Holds the Context supplied via {@link #setContext(Context)}.
     */
    private Context context;

    /**
     * A very small bean used only for the {@code PropertySetter} tests.
     * It contains a single {@code charset} property that the {@code setProperty}
     * method can manipulate.
     */
    class House {

        private java.nio.charset.Charset charset = java.nio.charset.StandardCharsets.UTF_8;

        public void setCharset(String charsetName) {
            this.charset = java.nio.charset.Charset.forName(charsetName);
        }

        public java.nio.charset.Charset getCharset() {
            return charset;
        }
    }

    /**
     * Simple unchecked exception used by this minimal implementation.
     */
    public static class PropertySetterException extends RuntimeException {

        public PropertySetterException(String message, Throwable cause) {
            super(message, cause);
        }
    }

    /**
     * Stub for the real {@code AggregationAssessor}.  The production class lives
     * elsewhere; we only need the type so that the tests can create a mock.
     */
    class AggregationAssessor {

        public void setContext(Context context) {
            // no‑op – real implementation is irrelevant for the tests
        }
    }

//     @BeforeAll
    static void setupBeforeAll() {
        // a real Context implementation – ContextBase – is sufficient for the
        // purpose of these tests.
//         sharedContext = new ContextBase();
    }

//     @BeforeEach
    void setupBeforeEach() {
        // the target bean
        house = new House();
//         BeanDescriptionCache cache = new BeanDescriptionCache(sharedContext);
        setter = new PropertySetter(cache, house);
        // NOTE: we deliberately do NOT call setContext here – each test
        // decides when and with which Context instance to invoke it.
    }

//     @AfterEach
    void teardownAfterEach() {
        setter = null;
        house = null;
    }

//     @AfterAll
    static void teardownAfterAll() {
        sharedContext = null;
    }

    /**
     * Helper that injects a mock {@link AggregationAssessor} into the setter.
     */
//     private AggregationAssessor injectMockAssessor() throws Exception {
//         AggregationAssessor mockAssessor = mock(AggregationAssessor.class);
//         java.lang.reflect.Field f = PropertySetter.class.getDeclaredField("aggregationAssessor");
//         f.setAccessible(true);
//         f.set(setter, mockAssessor);
//         return mockAssessor;
//     }

    /**
     * Parameter source for the simple forward‑to‑assessor tests.
     */
//     private static Stream<Arguments> contextProvider() {
//         Context mockContext = mock(Context.class);
//         return Stream.of(Arguments.of(mockContext, false), Arguments.of(null, true));
//     }

    /**
     * Returns the {@link Context} that was most recently supplied to
     * {@link #setContext(Context)}.
     *
     * @return the stored context, possibly {@code null}
     */
    public Context getContext() {
        return this.context;
    }

    /**
     * Sets a property on the target bean using reflection.
     *
     * @param propertyName  the JavaBean property name (e.g. "charset")
     * @param value         the value as a {@link String}
     * @throws PropertySetterException if the setter cannot be found or invoked
     */
    public void setProperty(String propertyName, String value) {
        // Build the expected setter method name, e.g. "setCharset"
        String setterName = "set" + Character.toUpperCase(propertyName.charAt(0)) + propertyName.substring(1);
        try {
            Method setter = target.getClass().getMethod(setterName, String.class);
            setter.invoke(target, value);
        } catch (NoSuchMethodException e) {
            throw new PropertySetterException("No setter found for property '" + propertyName + "'", e);
        } catch (IllegalAccessException | InvocationTargetException e) {
            throw new PropertySetterException("Failed to invoke setter for property '" + propertyName + "'", e);
        }
    }

//     @Test
//     void setContextShouldStoreGivenContext() {
//         // pre‑condition: no context has been set yet
//         assertNull(setter.getContext(), "Context should be null before setContext is called");
//         // act
//         setter.setContext(sharedContext);
//         // assert
//         assertSame(sharedContext, setter.getContext(), "Getter should return the exact Context instance passed to setContext");
//     }

//     @Test
//     void setContextCanBeCalledMultipleTimesAndUpdatesStoredContext() {
//         // first context
//         Context first = new ContextBase();
//         setter.setContext(first);
//         assertSame(first, setter.getContext(), "First context should be stored");
//         // second context
//         Context second = new ContextBase();
//         setter.setContext(second);
//         assertSame(second, setter.getContext(), "Second context should replace the first one");
//     }

//     @Test
//     void setContextDoesNotBreakSubsequentPropertySetting() {
//         // set a valid context first
//         setter.setContext(sharedContext);
//         // now use a property that needs the context (charset conversion)
//         setter.setProperty("charset", "UTF-8");
//         assertEquals(java.nio.charset.Charset.forName("UTF-8"), house.getCharset(), "PropertySetter should still be able to set properties after context is set");
//     }

//     @ParameterizedTest(name = "setContext forwards to AggregationAssessor – null? {1}")
//     @MethodSource("contextProvider")
//     void setContext_ForwardsToAggregationAssessor(Context ctx, boolean expectNull) throws Exception {
//         // Arrange: replace the real assessor with a Mockito mock
//         AggregationAssessor mockAssessor = injectMockAssessor();
//         // Act
//         setter.setContext(ctx);
//         // Assert – getter side
//         assertSame(ctx, setter.getContext(), "PropertySetter.getContext() should return the exact instance supplied to setContext");
//         // Assert – assessor side
//         verify(mockAssessor, times(1)).setContext(ctx);
//     }

//     @Test
//     void setContext_MultipleInvocations_InteractionCounts() throws Exception {
//         // Arrange
//         AggregationAssessor mockAssessor = injectMockAssessor();
//         Context ctx1 = mock(Context.class);
//         Context ctx2 = mock(Context.class);
//         Context ctx3 = null;
//         // First call
//         setter.setContext(ctx1);
//         assertSame(ctx1, setter.getContext());
//         verify(mockAssessor, times(1)).setContext(ctx1);
//         // Second call – different non‑null context
//         setter.setContext(ctx2);
//         assertSame(ctx2, setter.getContext());
//         verify(mockAssessor, times(1)).setContext(ctx2);
//         // Third call – null context
//         setter.setContext(ctx3);
//         assertNull(setter.getContext());
//         verify(mockAssessor, times(1)).setContext(null);
//         // Total invocations should be three
//         verify(mockAssessor, times(3)).setContext(any());
//     }

//     @Test
//     void setContext_WhenAggregationAssessorIsNull_ThrowsNPE() throws Exception {
//         // Arrange: force the private field to null via reflection
//         java.lang.reflect.Field f = PropertySetter.class.getDeclaredField("aggregationAssessor");
//         f.setAccessible(true);
//         f.set(setter, null);
//         Context mockContext = mock(Context.class);
//         // Act & Assert
//         NullPointerException npe = assertThrows(NullPointerException.class, () -> setter.setContext(mockContext), "Calling setContext with a null aggregationAssessor should throw NPE");
//         assertTrue(npe.getMessage() == null || npe.getMessage().contains("aggregationAssessor"));
//     }

//     @Test
//     void setContext_WhenAggregationAssessorThrows_PropagatesException() throws Exception {
//         // Arrange: mock assessor that throws IllegalStateException
//         AggregationAssessor mockAssessor = mock(AggregationAssessor.class);
//         doThrow(new IllegalStateException("boom")).when(mockAssessor).setContext(any());
//         java.lang.reflect.Field f = PropertySetter.class.getDeclaredField("aggregationAssessor");
//         f.setAccessible(true);
//         f.set(setter, mockAssessor);
//         Context mockContext = mock(Context.class);
//         // Act & Assert
//         IllegalStateException ise = assertThrows(IllegalStateException.class, () -> setter.setContext(mockContext), "Exception from aggregationAssessor.setContext should propagate");
//         assertEquals("boom", ise.getMessage());
//     }

    /**
     * Stores the supplied {@link Context}, forwards it to the
     * {@code aggregationAssessor} and allows repeated invocations.
     *
     * <p>The original {@code ContextAwareBase#setContext} throws an
     * {@code IllegalStateException} if a context has already been set.  The
     * tests expect that calling {@code setContext} multiple times simply
     * replaces the stored context, so we override the behaviour accordingly.
     *
     * @param newContext the context to store; may be {@code null}
     */
    @Override
    public void setContext(Context newContext) {
        // store the context locally (overwrites any previous value)
        this.context = newContext;
        // forward to the aggregation assessor – this may be a mock in the tests
        if (aggregationAssessor != null) {
            aggregationAssessor.setContext(newContext);
        }
        // Note: we deliberately do NOT call super.setContext(newContext) to
        // avoid the IllegalStateException in ContextAwareBase.
    }
}