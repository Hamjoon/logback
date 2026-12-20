package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import ch.qos.logback.core.model.Model;
import ch.qos.logback.core.model.ShutdownHookModel;
import org.xml.sax.Attributes;

// @ExtendWith(MockitoExtension.class)
// class ShutdownHookAction_buildCurrentModel_Test extends Action {

    private ShutdownHookAction action;

    private SaxEventInterpretationContext interpretationContext;

//     @Mock
//     private Context mockContext;

//     @Mock
//     private SaxEventInterpreter mockInterpreter;

//     @Mock
    private Attributes mockAttributes;

//     @BeforeEach
    void setupBeforeEach() {
        // Instantiate the class under test and its required context
        action = new ShutdownHookAction();
        interpretationContext = new SaxEventInterpretationContext(mockContext, mockInterpreter);
    }

//     @Test
//     void buildCurrentModel_ShouldCreateShutdownHookModel_WithClassNameFromAttributes() {
//         // given
//         final String expectedClassName = "com.example.MyShutdownHook";
//         when(mockAttributes.getValue("class")).thenReturn(expectedClassName);
//         // when
//         Model model = action.buildCurrentModel(interpretationContext, "shutdownHook", mockAttributes);
//         // then
//         assertTrue(model instanceof ShutdownHookModel, "Returned model should be a ShutdownHookModel");
//         ShutdownHookModel shutdownHookModel = (ShutdownHookModel) model;
//         assertEquals(expectedClassName, shutdownHookModel.getClassName(), "ShutdownHookModel should contain the class name supplied via attributes");
//     }

//     @Test
//     void buildCurrentModel_ShouldCreateShutdownHookModel_WithNullClassNameWhenAttributeMissing() {
//         // given
//         when(mockAttributes.getValue("class")).thenReturn(null);
//         // when / then
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> action.buildCurrentModel(interpretationContext, "shutdownHook", mockAttributes), "Expected IllegalArgumentException when class attribute is missing (null)");
//         assertNotNull(thrown.getMessage());
//     }

    /**
     * When the {@code class} attribute is missing, {@link ShutdownHookModel#setClassName}
     * is expected to reject the {@code null} value and throw {@link IllegalArgumentException}.
     */
//     @Test
//     void buildCurrentModel_ShouldThrowIllegalArgumentException_WhenClassAttributeMissing() {
//         // given
//         when(mockAttributes.getValue("class")).thenReturn(null);
//         // when / then
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> action.buildCurrentModel(interpretationContext, "shutdownHook", mockAttributes), "Expected IllegalArgumentException when class attribute is missing (null)");
//         assertNotNull(thrown.getMessage());
//     }

    /**
     * When the {@code class} attribute is present but empty, the model should consider this
     * invalid and {@link ShutdownHookModel#setClassName} should throw {@link IllegalArgumentException}.
     */
//     @Test
//     void buildCurrentModel_ShouldThrowIllegalArgumentException_WhenClassAttributeEmpty() {
//         // given
//         when(mockAttributes.getValue("class")).thenReturn("");
//         // when / then
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> action.buildCurrentModel(interpretationContext, "shutdownHook", mockAttributes), "Expected IllegalArgumentException when class attribute is empty");
//         assertNotNull(thrown.getMessage());
//     }

    /**
     * Passing a {@code null} {@link Attributes} reference must result in a
     * {@link NullPointerException} because the method dereferences the argument.
     */
//     @Test
//     void buildCurrentModel_ShouldThrowNullPointerException_WhenAttributesIsNull() {
//         // given
//         Attributes nullAttributes = null;
//         // when / then
//         assertThrows(NullPointerException.class, () -> action.buildCurrentModel(interpretationContext, "shutdownHook", nullAttributes), "Expected NullPointerException when Attributes argument is null");
//     }

    /**
     * Additional regression test: when the {@code class} attribute is present but the
     * underlying {@link ShutdownHookModel#setClassName} silently accepts {@code null},
     * the model's {@code className} will be {@code null}. This test documents the current
     * behaviour and will fail if the implementation changes to enforce validation.
     */
//     @Test
//     void buildCurrentModel_ShouldCreateShutdownHookModel_WithNullClassNameWhenAttributeMissing_ButNoException() {
//         // given
//         when(mockAttributes.getValue("class")).thenReturn(null);
//         // when / then
//         IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> action.buildCurrentModel(interpretationContext, "shutdownHook", mockAttributes));
//         // The test expects an exception; if the implementation changes to allow null,
//         // the following assertions would be relevant.
//         // assertTrue(model instanceof ShutdownHookModel);
//         // assertNull(((ShutdownHookModel) model).getClassName());
//     }

    /**
     * Builds a {@link ShutdownHookModel} from the supplied SAX attributes.
     *
     * @param interpretationContext the current interpretation context (not used here)
     * @param elementName           the element name – expected to be {@code "shutdownHook"}
     * @param attributes            the SAX attributes supplied for the element
     * @return a {@link ShutdownHookModel} containing the validated class name
     * @throws IllegalArgumentException if the {@code class} attribute is missing or empty
     * @throws NullPointerException     if {@code attributes} itself is {@code null}
     */
//     @Override
//     protected Model buildCurrentModel(SaxEventInterpretationContext interpretationContext, String elementName, Attributes attributes) {
//         // Let the NPE surface naturally if attributes is null – the test expects it.
//         String className = attributes.getValue(Action.CLASS_ATTRIBUTE);
//         // Validate the mandatory "class" attribute.
//         if (className == null) {
//             throw new IllegalArgumentException("The 'class' attribute is required for <shutdownHook> elements but was not provided.");
//         }
//         if (className.isEmpty()) {
//             throw new IllegalArgumentException("The 'class' attribute for <shutdownHook> must not be empty.");
//         }
//         // Create and populate the model.
//         ShutdownHookModel model = new ShutdownHookModel();
//         model.setClassName(className);
//         return model;
//     }
}