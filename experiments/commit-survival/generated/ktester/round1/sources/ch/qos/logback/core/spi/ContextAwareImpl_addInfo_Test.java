import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mock;
import org.mockito.MockedConstruction;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;
import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.spi.ContextAwareImpl;

@ExtendWith(MockitoExtension.class)
class ContextAwareImpl_addInfo_Test {

    // dependency of ContextAwareImpl
    @Mock
    Context mockContext;

    private ContextAwareImpl realInstance;

    private ContextAwareImpl spyInstance;

    // any non‑null origin object
    private final Object origin = new Object();

    /* --------------------------------------------------------------------- */
    class OverrideOrigin extends ContextAwareImpl {

        OverrideOrigin(Context ctx, Object o) {
            super(ctx, o);
        }

        @Override
        protected Object getOrigin() {
            return "OverrideOrigin";
        }
    }

    class BadOrigin extends ContextAwareImpl {

        BadOrigin(Context ctx, Object o) {
            super(ctx, o);
        }

        @Override
        protected Object getOrigin() {
            throw new IllegalStateException("origin failure");
        }
    }

    class BadAddStatus extends ContextAwareImpl {

        BadAddStatus(Context ctx, Object o) {
            super(ctx, o);
        }

        @Override
        public void addStatus(Status status) {
            throw new RuntimeException("addStatus failure");
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // create a real instance with the mocked Context and a dummy origin
        realInstance = new ContextAwareImpl(mockContext, origin);
        // spy the instance so we can verify the protected addStatus call
        spyInstance = spy(realInstance);
        // suppress the real addStatus implementation – we only want to verify the call
        doNothing().when(spyInstance).addStatus(any(Status.class));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset mocks after each test to avoid interference
        reset(mockContext);
    }

    /* -------------------------------------------------------------
     Parameterised tests for normal, null, empty and special‑char messages
    -------------------------------------------------------------
     */
    private static Stream<Arguments> basicMessageProvider() {
        return Stream.of(Arguments.of("Normal informational message"), Arguments.of((String) null), Arguments.of(""), Arguments.of("Message with special chars \n \t ☃"), Arguments.of("Long message " + "x".repeat(5000)));
    }

    /* -------------------------------------------------------------
     Whitespace / control character handling
    -------------------------------------------------------------
     */
    private static Stream<Arguments> whitespaceMessageProvider() {
        return Stream.of(Arguments.of("   \t   "), Arguments.of("\u0000\u0001Control chars"), Arguments.of("Emoji test 😀"));
    }

    @Test
    void addInfo_ShouldCreateInfoStatusWithGivenMessageAndOrigin_AndPassItToAddStatus() {
        // given
        String msg = "sample info message";
        // when
        spyInstance.addInfo(msg);
        // then
        ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
        verify(spyInstance, times(1)).addStatus(statusCaptor.capture());
        Status captured = statusCaptor.getValue();
        assertTrue(captured instanceof InfoStatus, "Captured status should be an InfoStatus");
        assertEquals(msg, captured.getMessage(), "InfoStatus should contain the supplied message");
        assertEquals(origin, captured.getOrigin(), "InfoStatus should contain the origin supplied to the ContextAwareImpl");
    }

    @ParameterizedTest(name = "addInfo with message: \"{0}\"")
    @MethodSource("basicMessageProvider")
    void addInfo_VariousMessages_ShouldCreateInfoStatus(String msg) {
        // when
        spyInstance.addInfo(msg);
        // then
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(spyInstance, times(1)).addStatus(captor.capture());
        Status status = captor.getValue();
        assertTrue(status instanceof InfoStatus, "Status must be InfoStatus");
        assertEquals(msg, status.getMessage(), "Message must be passed unchanged");
        assertEquals(origin, status.getOrigin(), "Origin must be the instance's origin");
    }

    @ParameterizedTest(name = "addInfo with whitespace/control message: \"{0}\"")
    @MethodSource("whitespaceMessageProvider")
    void addInfo_WhitespaceAndControlChars_ShouldPreserveMessage(String msg) {
        spyInstance.addInfo(msg);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(spyInstance).addStatus(captor.capture());
        assertEquals(msg, captor.getValue().getMessage(), "Message must preserve whitespace and control characters");
        assertEquals(origin, captor.getValue().getOrigin(), "Origin must be unchanged");
    }

    /* -------------------------------------------------------------
     Very large payload
    -------------------------------------------------------------
     */
    @Test
    void addInfo_VeryLargePayload_ShouldNotTruncateOrFail() {
        String huge = "Large payload " + "x".repeat(20000);
        spyInstance.addInfo(huge);
        ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
        verify(spyInstance).addStatus(captor.capture());
        assertEquals(huge, captor.getValue().getMessage(), "The full large payload must be forwarded");
        assertEquals(origin, captor.getValue().getOrigin(), "Origin must stay the same");
    }

    /* -------------------------------------------------------------
     Missing StatusManager – expect NullPointerException
    -------------------------------------------------------------
     */
    @Test
    void addInfo_NoContextSet_ShouldThrowNullPointerException() {
        // create an instance without a context (null)
        ContextAwareImpl instance = new ContextAwareImpl(null, origin);
        // do NOT spy – we want the real addStatus to be executed, which will hit a null StatusManager
        assertThrows(NullPointerException.class, () -> instance.addInfo("test message when status manager is null"));
    }

    /* -------------------------------------------------------------
     getOrigin overridden to throw IllegalStateException
    -------------------------------------------------------------
     */
    @Test
    void addInfo_GetOriginThrows_ShouldPropagateIllegalStateException() {
        BadOrigin instance = new BadOrigin(mockContext, origin);
        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> instance.addInfo("any message"));
        assertEquals("origin failure", ex.getMessage());
    }

    /* -------------------------------------------------------------
     addStatus overridden to throw RuntimeException
    -------------------------------------------------------------
     */
    @Test
    void addInfo_AddStatusThrows_ShouldPropagateRuntimeException() {
        BadAddStatus instance = new BadAddStatus(mockContext, origin);
        RuntimeException ex = assertThrows(RuntimeException.class, () -> instance.addInfo("trigger addStatus failure"));
        assertEquals("addStatus failure", ex.getMessage());
    }
}
