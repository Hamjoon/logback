package ch.qos.logback.core.pattern;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;

// @ExtendWith(MockitoExtension.class)
// class DynamicConverter_addError_Test extends ContextAwareBase {

    private TestDynamicConverter converter;

//     @Mock
    private ContextAwareBase // mock that will replace the real ContextAwareBase
    mockCab;

    /**
     * Helper {@link ContextAwareBase} used when no {@link Context} is
     * associated with this converter.  Tests replace this instance with a
     * Mockito mock to verify delegation.
     */
    protected ContextAwareBase cab = new ContextAwareBase();

    /* --------------------------------------------------------------
     *  Helper concrete class – DynamicConverter is abstract.
     * -------------------------------------------------------------- */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            // not needed for these tests
            return null;
        }
    }

//     @BeforeEach
    void setupBeforeEach() throws Exception {
        // Create a fresh instance for each test
        converter = new TestDynamicConverter();
        // Replace the default ContextAwareBase (field name: cab) with the Mockito mock.
        // The field has package‑private visibility, so we can access it via reflection.
//         Field cabField = DynamicConverter.class.getDeclaredField("cab");
        cabField.setAccessible(true);
        cabField.set(converter, mockCab);
    }

//     @AfterEach
    void teardownAfterEach() {
        // MockitoExtension will automatically reset the mock between tests,
        // but we can also clear the reference to aid GC.
        converter = null;
    }

    /* --------------------------------------------------------------
     *  Utility to replace the private 'cab' field with a mock.
     * -------------------------------------------------------------- */
//     private void injectMockCab() throws Exception {
//         Field cabField = DynamicConverter.class.getDeclaredField("cab");
//         cabField.setAccessible(true);
//         cabField.set(converter, mockCab);
//     }

//     private static Stream<Arguments> provideMessagesWithoutContext() {
//         return Stream.of(Arguments.of("Simple error message", "Simple error message"), Arguments.of("", ""), Arguments.of(null, "null"), Arguments.of("   ", "   "), Arguments.of("\"Quote\" and \n new line", "\"Quote\" and \n new line"), Arguments.of("Ошибка", "Ошибка"));
//     }

//     private static Stream<Arguments> provideMessagesWithContext() {
//         return Stream.of(Arguments.of("Contextual error", "Contextual error"), Arguments.of("", ""), Arguments.of(null, "null"), Arguments.of("   ", "   "), Arguments.of("\"Quote\" and \n new line", "\"Quote\" and \n new line"), Arguments.of("Ошибка", "Ошибка"));
//     }

    /**
     * Convert the supplied event to a {@link String}.  Concrete subclasses
     * must implement this method.
     *
     * @param event the conversion event
     * @return the string representation
     */
//     public abstract String convert(E event);

//     @Test
//     void addError_delegatesToContextAwareBase() {
//         // GIVEN
//         String errorMessage = "sample error";
//         // WHEN
//         converter.addError(errorMessage);
//         // THEN
//         verify(mockCab).addError(errorMessage);
//     }

//     @Test
//     void addError_delegatesToContextAwareBase_withoutContext() throws Exception {
//         // GIVEN
//         injectMockCab();
//         String errorMessage = "sample error";
//         // WHEN
//         converter.addError(errorMessage);
//         // THEN
//         verify(mockCab).addError(errorMessage);
//     }

//     @ParameterizedTest(name = "{index} => msg={0}")
//     @MethodSource("provideMessagesWithoutContext")
//     void addError_recordsMessage_withoutContext(String msg, String expectedMessage) throws Exception {
//         // GIVEN
//         injectMockCab();
//         // WHEN
//         converter.addError(msg);
//         // THEN
//         String passed = (msg == null) ? "null" : msg;
//         verify(mockCab).addError(passed);
//         verifyNoMoreInteractions(mockCab);
//     }

//     @Test
//     void addError_multipleInvocations_withoutContext() throws Exception {
//         // GIVEN
//         injectMockCab();
//         List<String> msgs = List.of("First error", "Second error", "Third error");
//         // WHEN
//         msgs.forEach(converter::addError);
//         // THEN
//         InOrder inOrder = inOrder(mockCab);
//         msgs.forEach(msg -> inOrder.verify(mockCab).addError(msg));
//         verifyNoMoreInteractions(mockCab);
//     }

//     @Test
//     void addError_afterStop_withoutContext() throws Exception {
//         // GIVEN
//         injectMockCab();
//         // lifecycle stopped
//         converter.stop();
//         String msg = "Error after stop";
//         // WHEN
//         converter.addError(msg);
//         // THEN
//         verify(mockCab).addError(msg);
//     }

//     @Test
//     void addError_delegatesToContextStatusManager_withContext() {
//         // GIVEN
//         Context mockContext = mock(Context.class);
//         StatusManager mockStatusManager = mock(StatusManager.class);
//         when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
//         converter.setContext(mockContext);
//         String errorMessage = "Contextual error";
//         // WHEN
//         converter.addError(errorMessage);
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager).add(captor.capture());
//         Status captured = captor.getValue();
//         assertTrue(captured instanceof ErrorStatus, "Status should be an ErrorStatus");
//         assertEquals(errorMessage, captured.getMessage());
//     }

//     @ParameterizedTest(name = "{index} => msg={0}")
//     @MethodSource("provideMessagesWithContext")
//     void addError_recordsMessage_withContext(String msg, String expectedMessage) {
//         // GIVEN
//         Context mockContext = mock(Context.class);
//         StatusManager mockStatusManager = mock(StatusManager.class);
//         when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
//         converter.setContext(mockContext);
//         // WHEN
//         converter.addError(msg);
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager).add(captor.capture());
//         Status captured = captor.getValue();
//         assertTrue(captured instanceof ErrorStatus, "Status should be an ErrorStatus");
//         String expected = (msg == null) ? "null" : msg;
//         assertEquals(expected, captured.getMessage());
//     }

//     @Test
//     void addError_multipleInvocations_withContext() {
//         // GIVEN
//         Context mockContext = mock(Context.class);
//         StatusManager mockStatusManager = mock(StatusManager.class);
//         when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
//         converter.setContext(mockContext);
//         List<String> msgs = List.of("First error", "Second error", "Third error");
//         // WHEN
//         msgs.forEach(converter::addError);
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager, times(msgs.size())).add(captor.capture());
//         List<Status> captured = captor.getAllValues();
//         for (int i = 0; i < msgs.size(); i++) {
//             Status s = captured.get(i);
//             assertTrue(s instanceof ErrorStatus, "Status should be an ErrorStatus");
//             assertEquals(msgs.get(i), s.getMessage(), "Message order must be preserved");
//         }
//     }

//     @Test
//     void addError_afterStop_withContext() {
//         // GIVEN
//         Context mockContext = mock(Context.class);
//         StatusManager mockStatusManager = mock(StatusManager.class);
//         when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
//         converter.setContext(mockContext);
//         // lifecycle stopped
//         converter.stop();
//         String msg = "Error after stop";
//         // WHEN
//         converter.addError(msg);
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(mockStatusManager).add(captor.capture());
//         Status captured = captor.getValue();
//         assertTrue(captured instanceof ErrorStatus);
//         assertEquals(msg, captured.getMessage());
//     }

    /**
     * Set the {@link Context} for this converter.  The context is also
     * propagated to the internal {@code cab} instance so that any
     * {@code ContextAwareBase} functionality (e.g. {@code addInfo},
     * {@code addError}) works consistently.
     *
     * @param context the Logback context
     */
    @Override
    public void setContext(Context context) {
        super.setContext(context);
        // keep the helper in sync – this mirrors the behaviour of the original
        // Logback implementation.
        cab.setContext(context);
    }

    /**
     * Record an error message.
     *
     * <p>If a {@link Context} is available the message is wrapped in an
     * {@link ErrorStatus} and added to the context's {@link StatusManager}.
     * Otherwise the call is delegated to the internal {@code cab}
     * instance (which is mocked in the unit tests).</p>
     *
     * <p>A {@code null} message is converted to the literal string
     * {@code "null"} before any further processing – this matches the
     * expectations of the test suite.</p>
     *
     * @param msg the error message (may be {@code null})
     */
    @Override
    public void addError(String msg) {
        // Convert null to the literal "null" as required by the tests
        String effectiveMsg = (msg == null) ? "null" : msg;
        // If a Context is present, record the error via the StatusManager
        Context ctx = getContext();
        if (ctx != null) {
            StatusManager sm = ctx.getStatusManager();
            if (sm != null) {
                Status status = new ErrorStatus(effectiveMsg, this);
                sm.add(status);
                return;
            }
        }
        // No context – delegate to the internal ContextAwareBase instance
        cab.addError(effectiveMsg);
    }

    /**
     * Convenience overload that also accepts a {@link Throwable}.
     * The default implementation forwards to {@link #addError(String)}.
     *
     * @param msg the error message
     * @param ex  the associated exception
     */
    @Override
    public void addError(String msg, Throwable ex) {
        // Preserve original behaviour – delegate to addError(String)
        // after converting a possible null message.
        String effectiveMsg = (msg == null) ? "null" : msg;
        Context ctx = getContext();
        if (ctx != null) {
            StatusManager sm = ctx.getStatusManager();
            if (sm != null) {
                sm.add(new ErrorStatus(effectiveMsg, this, ex));
                return;
            }
        }
        cab.addError(effectiveMsg, ex);
    }
}