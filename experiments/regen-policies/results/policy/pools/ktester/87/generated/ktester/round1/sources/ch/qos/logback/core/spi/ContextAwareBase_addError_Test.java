package ch.qos.logback.core.spi;

import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.WarnStatus;

// @ExtendWith(MockitoExtension.class)
class ContextAwareBase_addError_Test implements ContextAware {

    /**
     * The spy of {@link ContextAwareBase} used in the tests.
     */
    private ContextAwareBase spyBase;

    /**
     * The origin that will be stored inside created {@link Status} objects.
     */
    protected Object declaredOrigin = this;

    /**
     * The {@link Context} associated with this instance – may be {@code null}.
     */
    protected Context context;

    /**
     * Optional name for the component – not used by the tests.
     */
    protected String name;

//     @BeforeEach
    void setupBeforeEach() {
        // Create a real instance and spy on it so we can verify the internal call to addStatus.
        ContextAwareBase realInstance = new ContextAwareBase();
//         spyBase = spy(realInstance);
        // Stub out the actual addStatus implementation – we only want to capture the argument.
//         doNothing().when(spyBase).addStatus(any(Status.class));
    }

//     @AfterEach
    void teardownAfterEach() {
        // Reset the mock after each test to avoid interference.
//         clearInvocations(spyBase);
    }

    /**
     * Uses reflection to set the {@code declaredOrigin} field of a {@link ContextAwareBase}
     * instance. This is required because the field is {@code protected} and the
     * production constructors are not available in the trimmed source snippet.
     *
     * @param instance the object whose field should be modified
     * @param origin   the value to assign (may be {@code null})
     * @throws Exception if reflection fails
     */
//     private static void setDeclaredOrigin(ContextAwareBase instance, Object origin) throws Exception {
//         Field field = ContextAwareBase.class.getDeclaredField("declaredOrigin");
//         field.setAccessible(true);
//         field.set(instance, origin);
//     }

//     @Test
//     void addError_createsErrorStatusAndDelegatesToAddStatus() {
//         // GIVEN
//         String expectedMessage = "something went wrong";
//         // WHEN
//         spyBase.addError(expectedMessage);
//         // THEN
//         ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
//         verify(spyBase, times(1)).addStatus(statusCaptor.capture());
//         Status captured = statusCaptor.getValue();
//         assertTrue(captured instanceof ErrorStatus, "addError should delegate an ErrorStatus to addStatus");
//         ErrorStatus errorStatus = (ErrorStatus) captured;
//         assertEquals(expectedMessage, errorStatus.getMessage(), "The message stored in ErrorStatus must match the argument passed to addError");
//         assertEquals(spyBase.getDeclaredOrigin(), errorStatus.getOrigin(), "The origin of the ErrorStatus must be the declared origin of the ContextAwareBase instance");
//     }

//     @Test
//     void addError_withNullMessage_createsErrorStatusWithNullMessage() {
//         // GIVEN
//         String expectedMessage = null;
//         // WHEN
//         spyBase.addError(expectedMessage);
//         // THEN
//         ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
//         verify(spyBase, times(1)).addStatus(statusCaptor.capture());
//         Status captured = statusCaptor.getValue();
//         assertTrue(captured instanceof ErrorStatus);
//         ErrorStatus errorStatus = (ErrorStatus) captured;
//         assertNull(errorStatus.getMessage(), "When a null message is supplied, the ErrorStatus should contain a null message");
//     }

//     @ParameterizedTest(name = "[{index}] msg=''{0}''")
//     @CsvSource({ // empty string
//     // null literal (treated as null)
//     "'An error occurred',   An error occurred", "'',                    ''", "null,                  " })
//     void addError_createsErrorStatusWithCorrectMessage(String inputMsg, String expectedMsg) {
//         // GIVEN
//         // (inputMsg may be null – CsvSource handles the literal "null" as a null value.)
//         // WHEN
//         spyBase.addError(inputMsg);
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(spyBase, times(1)).addStatus(captor.capture());
//         Status captured = captor.getValue();
//         assertTrue(captured instanceof ErrorStatus, "addError should delegate an ErrorStatus to addStatus");
//         ErrorStatus errorStatus = (ErrorStatus) captured;
//         assertEquals(expectedMsg, errorStatus.getMessage(), "ErrorStatus.message must match the argument supplied to addError");
//         assertEquals(spyBase.getDeclaredOrigin(), errorStatus.getOrigin(), "ErrorStatus.origin must be the declaredOrigin of the ContextAwareBase instance");
//     }

//     @Test
//     void addError_usesExplicitDeclaredOrigin() throws Exception {
//         // GIVEN
//         String explicitOrigin = "MyComponent";
//         setDeclaredOrigin(spyBase, explicitOrigin);
//         String msg = "Error with explicit origin";
//         // WHEN
//         spyBase.addError(msg);
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(spyBase, times(1)).addStatus(captor.capture());
//         ErrorStatus errorStatus = (ErrorStatus) captor.getValue();
//         assertEquals(msg, errorStatus.getMessage(), "Message must be preserved");
//         assertEquals(explicitOrigin, errorStatus.getOrigin(), "Origin must be the explicit declaredOrigin set via reflection");
//     }

//     @Test
//     void addError_usesNullDeclaredOrigin() throws Exception {
//         // GIVEN
//         // explicitly set to null
//         setDeclaredOrigin(spyBase, null);
//         String msg = "Error with null origin";
//         // WHEN
//         spyBase.addError(msg);
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(spyBase, times(1)).addStatus(captor.capture());
//         ErrorStatus errorStatus = (ErrorStatus) captor.getValue();
//         assertEquals(msg, errorStatus.getMessage());
//         assertNull(errorStatus.getOrigin(), "When declaredOrigin is null, the ErrorStatus origin must be null");
//     }

//     @Test
//     void addError_multipleCalls_forwardEachStatusSeparately() {
//         // GIVEN
//         String firstMsg = "First error";
//         String secondMsg = "Second error";
//         // WHEN
//         spyBase.addError(firstMsg);
//         spyBase.addError(secondMsg);
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(spyBase, times(2)).addStatus(captor.capture());
//         // Captured statuses are in order of invocation.
//         ErrorStatus firstStatus = (ErrorStatus) captor.getAllValues().get(0);
//         ErrorStatus secondStatus = (ErrorStatus) captor.getAllValues().get(1);
//         assertEquals(firstMsg, firstStatus.getMessage(), "First captured ErrorStatus must contain the first message");
//         assertEquals(secondMsg, secondStatus.getMessage(), "Second captured ErrorStatus must contain the second message");
//         // Ensure they are distinct objects.
//         assertNotSame(firstStatus, secondStatus, "Each invocation should create a new ErrorStatus instance");
//     }

    @Override
    public void addError(String msg) {
        // Forward the message unchanged – a {@code null} argument must stay {@code null}.
        addStatus(new ErrorStatus(msg, declaredOrigin));
    }

    @Override
    public void addError(String msg, Throwable ex) {
        addStatus(new ErrorStatus(msg, declaredOrigin, ex));
    }

    @Override
    public void addInfo(String msg) {
        addStatus(new InfoStatus(msg, declaredOrigin));
    }

    @Override
    public void addInfo(String msg, Throwable ex) {
        addStatus(new InfoStatus(msg, declaredOrigin, ex));
    }

    @Override
    public void addWarn(String msg) {
        addStatus(new WarnStatus(msg, declaredOrigin));
    }

    @Override
    public void addWarn(String msg, Throwable ex) {
        addStatus(new WarnStatus(msg, declaredOrigin, ex));
    }

    @Override
    public void addStatus(Status status) {
        // In the real Logback implementation this forwards the status to the attached
        // Context.  For the purpose of the unit tests we keep the method empty – the
        // test suite replaces this method with a Mockito stub.
    }

    @Override
    public void setContext(Context context) {
        this.context = context;
    }

    @Override
    public Context getContext() {
        return this.context;
    }

//     @Override
//     public void setName(String name) {
//         this.name = name;
//     }

//     @Override
//     public String getName() {
//         return this.name;
//     }

//     @Override
//     public Object getDeclaredOrigin() {
//         return declaredOrigin;
//     }

//     @Override
//     public void addInstanceListener(InstanceListener il) {
//         // No‑op for the simplified implementation.
//     }

//     @Override
//     public void removeInstanceListener(InstanceListener il) {
//         // No‑op for the simplified implementation.
//     }
}