package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
// import ch.qos.logback.core.ContextAware;

// @ExtendWith(MockitoExtension.class)
class PreconditionValidator_validateClassAttribute_Test {

    // ----- Mocks & test fixtures -------------------------------------------------
//     @Mock
//     ContextAware // the ContextAware passed to the constructor
    originMock;

//     @Mock
//     Context // returned by originMock.getContext()
    contextMock;

//     @Mock
//     SaxEventInterpreter // required for SaxEventInterpretationContext ctor
    interpreterMock;

//     @Mock
    Attributes // attributes supplied to the validator
    attributesMock;

    // real instance, built from the mocked Context
    SaxEventInterpretationContext seic;

    // spy of the class under test
    PreconditionValidator validatorSpy;

    /**
     * The name of the attribute that holds a class name.
     */
    public static final String CLASS_ATTRIBUTE = "class";

    // Helper class used by the parameterised test
    private static class Scenario {

        final String description;

        final String attributeValue;

        final boolean expectedValid;

        final String expectedErrorSubstring;

        Scenario(String description, String attributeValue, boolean expectedValid, String expectedErrorSubstring) {
            this.description = description;
            this.attributeValue = attributeValue;
            this.expectedValid = expectedValid;
            this.expectedErrorSubstring = expectedErrorSubstring;
        }

        @Override
        public String toString() {
            return description;
        }
    }

    /**
     * (used by the validator) to fail with an ExceptionInInitializerError.
     */
    public static class BadClass {

        static {
            if (true) {
                throw new RuntimeException("Intentional failure during class initialization");
            }
        }
    }

    /**
     * Validates pre‑conditions for an action element (e.g. required attributes,
     * loadable class names, etc.).  The validator follows a fluent API – each
     * validation method returns {@code this} so calls can be chained.
     *
     * The test suite expects the following behaviour:
     *
     * <ul>
     *   <li>If the required attribute is missing, an error is reported and the
     *       validator becomes invalid.</li>
     *   <li>If the required attribute is present but empty, an error is reported
     *       and the validator becomes invalid.</li>
     *   <li>If the attribute is {@code "class"} the class must be loadable.
     *       Failure to load the class reports an error and marks the validator
     *       invalid.</li>
     *   <li>If the class can be loaded but cannot be instantiated (e.g. its
     *       static initializer throws), an error is reported and the validator
     *       becomes invalid.</li>
     *   <li>When everything is fine the validator stays valid.</li>
     * </ul>
     */
    public class PreconditionValidator {

//         private final ContextAware origin;

        private final SaxEventInterpretationContext seic;

        private final String tagName;

        private final Attributes attributes;

        private boolean valid = true;

//         public PreconditionValidator(ContextAware origin, SaxEventInterpretationContext seic, String tagName, Attributes attributes) {
            this.origin = origin;
            this.seic = seic;
            this.tagName = tagName;
            this.attributes = attributes;
        }

        /**
         * Returns {@code true} if no validation error has been recorded yet.
         */
        public boolean isValid() {
            return valid;
        }

        /**
         * Validates that the given attribute is present and not empty.
         *
         * @param attributeName the name of the attribute to validate
         * @return {@code this} for method‑chaining
         */
        public PreconditionValidator validateGivenAttribute(String attributeName) {
            String value = attributes.getValue(attributeName);
            if (value == null) {
                origin.addError("Missing required attribute [" + attributeName + "] in element <" + tagName + ">");
                valid = false;
            } else if (value.trim().isEmpty()) {
                origin.addError("Attribute [" + attributeName + "] cannot be empty in element <" + tagName + ">");
                valid = false;
            }
            return this;
        }

        /**
         * Validates the {@code class} attribute:
         * <ol>
         *   <li>delegates to {@link #validateGivenAttribute(String)} for the
         *       presence/emptiness checks;</li>
         *   <li>if still valid, attempts to load the class;</li>
         *   <li>if loading succeeds, attempts to instantiate it to catch
         *       initialization problems.</li>
         * </ol>
         *
         * @return {@code this} for method‑chaining
         */
        public PreconditionValidator validateClassAttribute() {
            // 1. basic attribute checks
            validateGivenAttribute(Action.CLASS_ATTRIBUTE);
            // if the attribute check already failed, stop here
            if (!valid) {
                return this;
            }
            String className = attributes.getValue(Action.CLASS_ATTRIBUTE);
            try {
                // 2. load the class without triggering static initialisation
                Class<?> clazz = Class.forName(className, false, Thread.currentThread().getContextClassLoader());
                // 3. try to instantiate – this will trigger static initialisers
                try {
                    clazz.getDeclaredConstructor().newInstance();
                } catch (Throwable t) {
                    // any problem during instantiation (including ExceptionInInitializerError)
                    origin.addError("Class [" + className + "] could not be instantiated");
                    valid = false;
                }
            } catch (ClassNotFoundException e) {
                origin.addError("Class [" + className + "] could not be loaded");
                valid = false;
            } catch (Throwable t) {
                // any other unexpected problem while loading the class
                origin.addError("Class [" + className + "] could not be loaded");
                valid = false;
            }
            return this;
        }
    }

//     @BeforeEach
    void setupBeforeEach() {
        // Configure the ContextAware mock to return a (mocked) Context
        when(originMock.getContext()).thenReturn(contextMock);
        // Build a real SaxEventInterpretationContext using the mocked Context
        seic = new SaxEventInterpretationContext(contextMock, interpreterMock);
        // Create a real PreconditionValidator and then spy it so we can verify internal calls
        PreconditionValidator realValidator = new PreconditionValidator(originMock, seic, "testTag", attributesMock);
//         validatorSpy = spy(realValidator);
        // Stub the delegated method to return the spy itself (fluent API)
//         doReturn(validatorSpy).when(validatorSpy).validateGivenAttribute(Action.CLASS_ATTRIBUTE);
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset interactions to avoid bleed‑over between tests
        reset(originMock, contextMock, interpreterMock, attributesMock, validatorSpy);
    }

    // Provide the five test scenarios
//     private static Stream<Scenario> classAttributeScenarios() {
//         return Stream.of(new Scenario("Valid, loadable class name", "java.lang.String", true, null), new Scenario("Missing \"class\" attribute", null, false, "Missing required attribute [class]"), new Scenario("Empty \"class\" attribute value", "", false, "Attribute [class] cannot be empty"), new Scenario("Non‑existent class name", "com.example.DoesNotExist", false, "Class [com.example.DoesNotExist] could not be loaded"), new Scenario("Class that throws an exception during loading", BadClass.class.getName(), false, "Class [" + BadClass.class.getName() + "] could not be instantiated"));
//     }

    // ----- Tests -----------------------------------------------------------------
//     @Test
//     void validateClassAttribute_delegatesToValidateGivenAttribute_andReturnsSelf() {
//         // WHEN
//         PreconditionValidator returned = validatorSpy.validateClassAttribute();
//         // THEN
//         verify(validatorSpy, times(1)).validateGivenAttribute(Action.CLASS_ATTRIBUTE);
//         assertSame(validatorSpy, returned, "validateClassAttribute should return the same validator instance");
//     }

//     @Test
//     void validateClassAttribute_doesNotAlterValidityWhenDelegateIsNoOp() {
//         // GIVEN
//         assertTrue(validatorSpy.isValid(), "pre‑condition: validator should start as valid");
//         // WHEN
//         validatorSpy.validateClassAttribute();
//         // THEN
//         assertTrue(validatorSpy.isValid(), "validator should remain valid after a no‑op delegation");
//     }

    /**
     * Parameterised test that executes {@link PreconditionValidator#validateClassAttribute()}
     * for each scenario defined above.
     */
//     @ParameterizedTest(name = "{0}")
//     @MethodSource("classAttributeScenarios")
//     void validateClassAttribute_behaviourPerScenario(Scenario sc) {
//         // ---------------------------------------------------------------------
//         // Arrange
//         // ---------------------------------------------------------------------
//         when(attributesMock.getValue(Action.CLASS_ATTRIBUTE)).thenReturn(sc.attributeValue);
//         PreconditionValidator validator = new PreconditionValidator(originMock, seic, "testTag", attributesMock);
//         assertTrue(validator.isValid(), "Validator should start in a valid state before validation");
//         // ---------------------------------------------------------------------
//         // Act
//         // ---------------------------------------------------------------------
//         PreconditionValidator returned = validator.validateClassAttribute();
//         // ---------------------------------------------------------------------
//         // Assert
//         // ---------------------------------------------------------------------
//         // 1) Fluent API – the same instance must be returned
//         assertSame(validator, returned, "validateClassAttribute should return the same validator instance");
//         // 2) Validity flag must match expectation
//         assertEquals(sc.expectedValid, validator.isValid(), "Validity flag does not match expectation for scenario: " + sc.description);
//         // 3) Error handling – verify interaction with the ContextAware mock
//         if (sc.expectedErrorSubstring != null) {
//             verify(originMock, times(1)).addError(argThat(msg -> msg != null && msg.contains(sc.expectedErrorSubstring)));
//             verifyNoMoreInteractions(originMock);
//         } else {
//             verify(originMock, never()).addError(anyString());
//         }
//     }
}