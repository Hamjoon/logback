package ch.qos.logback.core.joran.action;

import ch.qos.logback.core.joran.spi.ActionException;
import ch.qos.logback.core.joran.spi.SaxEventInterpretationContext;
import org.xml.sax.Attributes;
import ch.qos.logback.core.spi.ContextAwareBase;

// @ExtendWith(MockitoExtension.class)
class ContextPropertyAction_begin_Test extends ContextAwareBase {

    /**
     * The action under test – created as a spy so that we can verify the protected
     *  {@code addError} call without invoking any real logging infrastructure.
     */
    private ContextPropertyAction actionSpy;

    /**
     * Mocked interpretation context – the concrete type is not used by the
     *  {@code begin} implementation, but it is required by the method signature.
     */
//     @Mock
    private SaxEventInterpretationContext mockEc;

    /**
     * Mocked SAX attributes – also not used by the implementation.
     */
//     @Mock
    private Attributes mockAttributes;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a fresh spy for each test to avoid cross‑test interference.
//         actionSpy = spy(new ContextPropertyAction());
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset Mockito interactions to keep each test isolated.
//         Mockito.reset(actionSpy, mockEc, mockAttributes);
    }

    /**
     * Supplies the argument sets for {@link #beginShouldAlwaysLogDeprecationMessage}.
     * The cases correspond to the JSON description, covering nulls, empty strings,
     * non‑null values, and a deliberately faulty {@link Attributes} mock.
     */
//     private static Stream<Arguments> provideBeginArguments() {
//         // Normal (non‑null) mocks
//         Attributes emptyAttrs = mock(Attributes.class);
//         // Non‑empty attributes (the method does not inspect them, but we provide a stub)
//         Attributes nonEmptyAttrs = mock(Attributes.class);
//         when(nonEmptyAttrs.getLength()).thenReturn(1);
//         when(nonEmptyAttrs.getQName(0)).thenReturn("someKey");
//         when(nonEmptyAttrs.getValue(0)).thenReturn("someValue");
//         // Attributes that throw on any interaction
//         Attributes throwingAttrs = mock(Attributes.class, invocation -> {
//             throw new UnsupportedOperationException("Attributes mock is faulty");
//         });
//         return // Standard execution
//         Stream.// Standard execution
//         of(Arguments.of(mock(SaxEventInterpretationContext.class), "contextProperty", emptyAttrs), Arguments.of(null, "anyName", null), Arguments.of(mock(SaxEventInterpretationContext.class), null, emptyAttrs), Arguments.of(null, null, null), Arguments.of(mock(SaxEventInterpretationContext.class), "someRandomName", null), Arguments.of(mock(SaxEventInterpretationContext.class), "contextProperty", nonEmptyAttrs), Arguments.of(mock(SaxEventInterpretationContext.class), "", emptyAttrs), Arguments.of(mock(SaxEventInterpretationContext.class), "contextProperty", throwingAttrs));
//     }

//     @Test
    void beginShouldAddExpectedErrorMessage() throws ActionException {
        // GIVEN – the spy and mocks are already prepared by @BeforeEach / @Mock
        // WHEN
        actionSpy.begin(mockEc, "anyElementName", mockAttributes);
        // THEN
//         verify(actionSpy).addError("The [contextProperty] element has been removed. Please use [property] element instead");
        // Ensure no other unexpected interactions with the spy.
//         verifyNoMoreInteractions(actionSpy);
    }

    /**
     * Parameterized test that covers all normal execution scenarios described in the
     * JSON test specification.  For every combination of arguments the method must:
     * <ul>
     *   <li>invoke {@code addError} exactly once with the fixed deprecation message,</li>
     *   <li>not throw any exception (including {@link NullPointerException}), and</li>
     *   <li>perform no other interactions with the spy.</li>
     * </ul>
     */
//     @ParameterizedTest(name = "[{index}] ec={0}, name={1}, attributes={2}")
//     @MethodSource("provideBeginArguments")
//     void beginShouldAlwaysLogDeprecationMessage(SaxEventInterpretationContext ec, String name, Attributes attributes) throws ActionException {
//         // WHEN
//         actionSpy.begin(ec, name, attributes);
//         // THEN – verify the exact error message and interaction count.
//         verify(actionSpy).addError("The [contextProperty] element has been removed. Please use [property] element instead");
//         verifyNoMoreInteractions(actionSpy);
//     }

    /**
     * Verifies that if a subclass overrides {@code addError} to throw a checked
     * {@link ActionException}, the exception propagates out of {@code begin}
     * unchanged.
     */
//     @Test
//     void beginShouldPropagateActionExceptionFromAddError() {
//         // GIVEN – subclass that throws a RuntimeException wrapping ActionException from addError
//         ContextPropertyAction throwingAction = new ContextPropertyAction() {
// 
//             @Override
//             public void addError(String msg) {
//                 throw new RuntimeException(new ActionException("simulated ActionException"));
//             }
//         };
//         // WHEN / THEN – the RuntimeException must be propagated and contain the ActionException as cause
//         RuntimeException ex = assertThrows(RuntimeException.class, () -> throwingAction.begin(mock(SaxEventInterpretationContext.class), "anyName", mock(Attributes.class)));
//         assertTrue(ex.getCause() instanceof ActionException);
//     }

    /**
     * Verifies that if a subclass overrides {@code addError} to throw a runtime
     * exception, the exception propagates out of {@code begin} unchanged.
     */
//     @Test
//     void beginShouldPropagateRuntimeExceptionFromAddError() {
//         // GIVEN – subclass that throws IllegalStateException from addError
//         ContextPropertyAction throwingAction = new ContextPropertyAction() {
// 
//             @Override
//             public void addError(String msg) {
//                 throw new IllegalStateException("simulated runtime exception");
//             }
//         };
//         // WHEN / THEN – the runtime exception must be propagated
//         assertThrows(IllegalStateException.class, () -> throwingAction.begin(mock(SaxEventInterpretationContext.class), null, mock(Attributes.class)));
//     }

    /**
     * Logs a deprecation message indicating that the {@code <contextProperty>}
     * element has been removed and that the {@code <property>} element should be
     * used instead.
     *
     * @param ec          the interpretation context (not used)
     * @param name        the element name (not used)
     * @param attributes  the element attributes (not used)
     * @throws ActionException never thrown by this implementation
     */
//     @Override
//     public final void begin(SaxEventInterpretationContext ec, String name, Attributes attributes) throws ActionException {
//         // The only behaviour required for the tests – emit the fixed deprecation error.
//         addError("The [contextProperty] element has been removed. Please use [property] element instead");
//     }

    /**
     * No-op implementation – the deprecated element never had any end‑processing.
     *
     * @param ec the interpretation context (not used)
     * @throws ActionException never thrown by this implementation
     */
//     @Override
//     public void end(SaxEventInterpretationContext ec) throws ActionException {
//         // intentionally empty
//     }
}