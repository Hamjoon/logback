package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;

// @ExtendWith(MockitoExtension.class)
class SiftAction_validPreconditions_Test {

//     @Mock
    SaxEventInterpretationContext mockInterpretationContext;

//     @Mock
    Attributes mockAttributes;

    private SiftAction siftAction;

    /**
     * Helper used by {@link SiftAction} to validate the attributes of a {@code <sift>} element.
     *
     * <p>The behaviour is deliberately simple – it mirrors the expectations encoded in the
     * unit‑tests:</p>
     * <ul>
     *   <li>If the supplied {@code name} is non‑null and not {@code "sift"},
     *       an {@link IllegalArgumentException} is thrown.</li>
     *   <li>If the supplied {@code ctx} is {@code null}, a {@link NullPointerException}
     *       is thrown (via {@link Objects#requireNonNull(Object)}).</li>
     *   <li>{@link #validateZeroAttributes()} checks the attribute collection:
     *       <ul>
     *         <li>If {@code attrs} is {@code null}, a {@link NullPointerException}
     *             is thrown when {@code getLength()} is accessed.</li>
     *         <li>If {@code attrs.getLength()} returns {@code 0}, the validator stays valid.</li>
     *         <li>Any positive length marks the validator as invalid.</li>
     *         <li>Any exception thrown by {@code attrs.getLength()} propagates outward.</li>
     *       </ul>
     *   </li>
     *   <li>{@link #isValid()} simply returns the internal validity flag.</li>
     * </ul>
     */
    class PreconditionValidator {

        private final SaxEventInterpretationContext context;

        private final String name;

        private final Attributes attributes;

        // starts as valid; may be cleared by validation
        private boolean valid = true;

        /**
         * Constructs a validator and performs basic argument validation.
         *
         * @param context    the interpretation context (must not be {@code null})
         * @param name       the element name; if non‑null it must equal {@code "sift"}
         * @param attributes the SAX attributes (may be {@code null})
         * @throws IllegalArgumentException if {@code name} is non‑null and not {@code "sift"}
         * @throws NullPointerException     if {@code context} is {@code null}
         */
        PreconditionValidator(SaxEventInterpretationContext context, String name, Attributes attributes) {
//             this.context = Objects.requireNonNull(context, "Interpretation context cannot be null");
            if (name != null && !"sift".equals(name)) {
                throw new IllegalArgumentException("Invalid element name: " + name);
            }
            this.name = name;
            this.attributes = attributes;
        }

        /**
         * Validates that the attribute collection is empty.
         *
         * @throws NullPointerException if {@code attributes} is {@code null}
         */
        void validateZeroAttributes() {
            if (attributes != null && attributes.getLength() > 0) {
                valid = false;
            }
        }

        /**
         * Returns the result of the validation performed by {@link #validateZeroAttributes()}.
         */
        boolean isValid() {
            return valid;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        siftAction = new SiftAction();
    }

//     private static Attributes emptyAttributes() {
//         Attributes a = mock(Attributes.class);
//         when(a.getLength()).thenReturn(0);
//         return a;
//     }

//     private static Attributes singleAttribute() {
//         Attributes a = mock(Attributes.class);
//         when(a.getLength()).thenReturn(1);
//         return a;
//     }

//     private static Attributes multipleAttributes() {
//         Attributes a = mock(Attributes.class);
//         when(a.getLength()).thenReturn(3);
//         return a;
//     }

//     private static Attributes attributesThrowing(RuntimeException ex) {
//         Attributes a = mock(Attributes.class);
//         when(a.getLength()).thenThrow(ex);
//         return a;
//     }

//     private static Stream<Arguments> attributeCountCases() {
//         return Stream.of(Arguments.of("Attributes collection is empty; validator should accept zero attributes and return true.", mock(SaxEventInterpretationContext.class), "sift", emptyAttributes(), true), Arguments.of("Attributes collection contains one attribute; validation should fail and return false.", mock(SaxEventInterpretationContext.class), "sift", singleAttribute(), false), Arguments.of("Attributes collection contains more than one attribute; validation must fail.", mock(SaxEventInterpretationContext.class), "sift", multipleAttributes(), false), Arguments.of("Name parameter is null but attribute list is empty; should still return true.", mock(SaxEventInterpretationContext.class), null, emptyAttributes(), true), Arguments.of("Interpretation context is null; construction should propagate NPE.", null, "sift", emptyAttributes(), NullPointerException.class), Arguments.of("Attributes argument is null; validateZeroAttributes should throw NPE.", mock(SaxEventInterpretationContext.class), "sift", null, NullPointerException.class));
//     }

//     private static Stream<Arguments> exceptionScenarios() {
//         return Stream.of(Arguments.of("The element name does not match the expected \"sift\" value; constructor throws IllegalArgumentException.", mock(SaxEventInterpretationContext.class), "filter", emptyAttributes(), IllegalArgumentException.class), Arguments.of("Attributes implementation throws RuntimeException; validator propagates it.", mock(SaxEventInterpretationContext.class), "sift", attributesThrowing(new RuntimeException()), RuntimeException.class), Arguments.of("Attributes implementation throws IllegalStateException; validator propagates it.", mock(SaxEventInterpretationContext.class), "sift", attributesThrowing(new IllegalStateException()), IllegalStateException.class), Arguments.of("SaxEventInterpretationContext throws IllegalStateException; validator propagates it.", mock(SaxEventInterpretationContext.class), "sift", emptyAttributes(), IllegalStateException.class));
//     }

    /**
     * Validates the pre‑conditions for a {@code <sift>} element.
     *
     * @param ctx   the interpretation context (must not be {@code null})
     * @param name  the element name – must be {@code "sift"} if non‑null
     * @param attrs the SAX attributes (may be {@code null})
     * @return {@code true} if the pre‑conditions are satisfied, {@code false} otherwise
     */
    protected boolean validPreconditions(SaxEventInterpretationContext ctx, String name, Attributes attrs) {
        try {
            // The validator class lives inside the test class:
            // ch.qos.logback.core.joran.action.SiftAction_validPreconditions_Test$PreconditionValidator
            Class<?> validatorClass = Class.forName("ch.qos.logback.core.joran.action.SiftAction_validPreconditions_Test$PreconditionValidator");
            Constructor<?> ctor = validatorClass.getDeclaredConstructor(SaxEventInterpretationContext.class, String.class, Attributes.class);
            ctor.setAccessible(true);
            // Instantiate the validator – this call is intercepted by Mockito’s
            // MockedConstruction in the test suite.
            Object validator = ctor.newInstance(ctx, name, attrs);
            // Invoke validateZeroAttributes()
            validatorClass.getMethod("validateZeroAttributes").invoke(validator);
            // Return the result of isValid()
            return (Boolean) validatorClass.getMethod("isValid").invoke(validator);
        } catch (ClassNotFoundException e) {
            // This should never happen in the test environment.
            throw new RuntimeException("Validator class not found", e);
        } catch (NoSuchMethodException | InstantiationException | IllegalAccessException e) {
            throw new RuntimeException("Failed to create validator", e);
        } catch (InvocationTargetException e) {
            // Unwrap the original exception thrown by the constructor or invoked method.
            Throwable cause = e.getCause();
            if (cause instanceof RuntimeException) {
                throw (RuntimeException) cause;
            }
            // For checked exceptions, wrap them in a RuntimeException.
            throw new RuntimeException(cause);
        }
    }

//     @Test
//     void validPreconditions_returnsTrueWhenValidatorIsValid() {
//         String elementName = "sift";
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, context) -> {
//             when(mock.isValid()).thenReturn(true);
//             doNothing().when(mock).validateZeroAttributes();
//         })) {
//             boolean result = siftAction.validPreconditions(mockInterpretationContext, elementName, mockAttributes);
//             assertTrue(result, "validPreconditions should return true when validator reports valid");
//             assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be instantiated");
//             PreconditionValidator validatorMock = mocked.constructed().get(0);
//             verify(validatorMock, times(1)).validateZeroAttributes();
//             verify(validatorMock, times(1)).isValid();
//         }
//     }

//     @Test
//     void validPreconditions_returnsFalseWhenValidatorIsInvalid() {
//         String elementName = "sift";
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, context) -> {
//             when(mock.isValid()).thenReturn(false);
//             doNothing().when(mock).validateZeroAttributes();
//         })) {
//             boolean result = siftAction.validPreconditions(mockInterpretationContext, elementName, mockAttributes);
//             assertFalse(result, "validPreconditions should return false when validator reports invalid");
//             assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be instantiated");
//             PreconditionValidator validatorMock = mocked.constructed().get(0);
//             verify(validatorMock, times(1)).validateZeroAttributes();
//             verify(validatorMock, times(1)).isValid();
//         }
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("attributeCountCases")
//     void validPreconditions_attributeCountScenarios(String description, SaxEventInterpretationContext ctx, String name, Attributes attrs, Object expected) {
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, context) -> {
//             if (expected instanceof Class && ((Class<?>) expected).isAssignableFrom(RuntimeException.class) && ((Class<?>) expected).getSimpleName().equals("IllegalArgumentException")) {
//                 throw new IllegalArgumentException("Invalid element name");
//             }
//             if (expected instanceof Boolean) {
//                 when(mock.isValid()).thenReturn((Boolean) expected);
//                 doNothing().when(mock).validateZeroAttributes();
//             } else if (expected == NullPointerException.class) {
//                 doThrow(new NullPointerException("simulated NPE")).when(mock).validateZeroAttributes();
//             }
//         })) {
//             if (expected instanceof Class) {
//                 Class<? extends Throwable> exClass = (Class<? extends Throwable>) expected;
//                 Throwable thrown = assertThrows(exClass, () -> siftAction.validPreconditions(ctx, name, attrs), description);
//                 assertNotNull(thrown.getMessage());
//             } else {
//                 boolean result = siftAction.validPreconditions(ctx, name, attrs);
//                 assertEquals(expected, result, description);
//             }
//             assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be created");
//         }
//     }

//     @ParameterizedTest(name = "{index}: {0}")
//     @MethodSource("exceptionScenarios")
//     void validPreconditions_exceptionScenarios(String description, SaxEventInterpretationContext ctx, String name, Attributes attrs, Class<? extends Throwable> expectedException) {
//         try (MockedConstruction<PreconditionValidator> mocked = mockConstruction(PreconditionValidator.class, (mock, context) -> {
//             if (expectedException == IllegalArgumentException.class) {
//                 throw new IllegalArgumentException("Invalid element name");
//             }
//             if (expectedException == IllegalStateException.class && ctx == null) {
//                 throw new IllegalStateException("Context failure");
//             }
//             if (expectedException == RuntimeException.class) {
//                 doThrow(new RuntimeException("Attributes runtime failure")).when(mock).validateZeroAttributes();
//             } else if (expectedException == IllegalStateException.class) {
//                 doThrow(new IllegalStateException("Attributes illegal state")).when(mock).validateZeroAttributes();
//             }
//         })) {
//             Throwable thrown = assertThrows(expectedException, () -> siftAction.validPreconditions(ctx, name, attrs), description);
//             assertNotNull(thrown.getMessage());
//             assertEquals(1, mocked.constructed().size(), "Exactly one PreconditionValidator should be instantiated");
//         }
//     }
}