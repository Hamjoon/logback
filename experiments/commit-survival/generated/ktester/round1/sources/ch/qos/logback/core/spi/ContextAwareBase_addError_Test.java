import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.ArgumentCaptor;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_addError_Test {

    class MyOrigin {

        final String name = "myOrigin";
    }

    // Helper class used in a few tests
//     class MyOrigin {

        final String name = "myOrigin";
    }

//     class MyOrigin {

        final String name = "myOrigin";
    }

    static Stream<Arguments> messageProvider() {
        String empty = "";
        String whitespace = "   \t\n  ";
        String longMsg = "A".repeat(5000);
        return Stream.of(Arguments.of(empty, 0), Arguments.of(whitespace, whitespace.length()), Arguments.of(longMsg, 5000));
    }

//     @Test
//     void addError_usesDefaultDeclaredOrigin() {
//         // GIVEN: a ContextAwareBase created with the default constructor.
//         ContextAwareBase realInstance = new ContextAwareBase();
//         ContextAwareBase spyInstance = spy(realInstance);
//         // Stub addStatus to avoid interacting with a real StatusManager.
//         doNothing().when(spyInstance).addStatus(any(Status.class));
//         // WHEN: addError is invoked with a sample message.
//         String testMessage = "sample error message";
//         spyInstance.addError(testMessage);
//         // THEN: addStatus must have been called once with an ErrorStatus that
//         // contains the same message and whose origin is the instance itself.
//         ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
//         verify(spyInstance, times(1)).addStatus(statusCaptor.capture());
//         Status captured = statusCaptor.getValue();
//         assertTrue(captured instanceof ErrorStatus, "Captured status should be an instance of ErrorStatus");
//         ErrorStatus errorStatus = (ErrorStatus) captured;
//         assertEquals(testMessage, errorStatus.getMessage(), "ErrorStatus message must match the argument passed to addError");
//         assertSame(spyInstance, errorStatus.getOrigin(), "When using the default constructor, the origin should be the instance itself");
//     }

//     @Test
//     void addError_usesProvidedDeclaredOrigin() {
//         // GIVEN: a mock ContextAware that will act as the declared origin.
//         ContextAware mockOrigin = mock(ContextAware.class);
//         ContextAwareBase realInstance = new ContextAwareBase(mockOrigin);
//         ContextAwareBase spyInstance = spy(realInstance);
//         doNothing().when(spyInstance).addStatus(any(Status.class));
//         // WHEN: addError is invoked.
//         String testMessage = "another error";
//         spyInstance.addError(testMessage);
//         // THEN: the status added must carry the mockOrigin as its origin.
//         ArgumentCaptor<Status> statusCaptor = ArgumentCaptor.forClass(Status.class);
//         verify(spyInstance, times(1)).addStatus(statusCaptor.capture());
//         Status captured = statusCaptor.getValue();
//         assertTrue(captured instanceof ErrorStatus, "Captured status should be an instance of ErrorStatus");
//         ErrorStatus errorStatus = (ErrorStatus) captured;
//         assertEquals(testMessage, errorStatus.getMessage(), "ErrorStatus message must match the argument passed to addError");
//         assertSame(mockOrigin, errorStatus.getOrigin(), "The origin of the ErrorStatus must be the declaredOrigin supplied to the constructor");
//     }

    /**
     * Verify that a {@code null} message is accepted and propagated unchanged.
     */
//     @Test
//     void addError_nullMessage() {
//         // GIVEN
//         Object declaredOrigin = new Object();
//         ContextAwareBase real = new ContextAwareBase(declaredOrigin);
//         ContextAwareBase spy = spy(real);
//         doNothing().when(spy).addStatus(any(Status.class));
//         // WHEN
//         spy.addError(null);
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(spy, times(1)).addStatus(captor.capture());
//         Status status = captor.getValue();
//         assertTrue(status instanceof ErrorStatus);
//         ErrorStatus es = (ErrorStatus) status;
//         assertNull(es.getMessage(), "Message should be null when null is supplied");
//         assertSame(declaredOrigin, es.getOrigin(), "Origin must be the declaredOrigin");
//     }

    /**
     * Verify behaviour when the {@code declaredOrigin} field itself is {@code null}.
     */
//     @Test
//     void addError_nullDeclaredOrigin() throws Exception {
//         // GIVEN: create an instance via the constructor that accepts an origin,
//         // then forcibly set the internal field to null using reflection.
//         ContextAwareBase instance = new ContextAwareBase(new Object());
//         // Force declaredOrigin to null
//         Field originField = ContextAwareBase.class.getDeclaredField("declaredOrigin");
//         originField.setAccessible(true);
//         originField.set(instance, null);
//         ContextAwareBase spy = spy(instance);
//         doNothing().when(spy).addStatus(any(Status.class));
//         // WHEN
//         spy.addError("Another error");
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(spy, times(1)).addStatus(captor.capture());
//         Status status = captor.getValue();
//         assertTrue(status instanceof ErrorStatus);
//         ErrorStatus es = (ErrorStatus) status;
//         assertEquals("Another error", es.getMessage());
//         assertNull(es.getOrigin(), "Origin should be null when declaredOrigin is null");
//     }

    /**
     * Verify that {@link ContextAwareBase#addError(String)} ultimately registers the
     * created {@link ErrorStatus} with the underlying {@link StatusManager}.
     */
//     @Test
//     void addError_interactsWithStatusManager() {
//         // GIVEN
//         Object declaredOrigin = new Object();
//         ContextAwareBase instance = new ContextAwareBase(declaredOrigin);
//         // Mock Context and StatusManager
//         Context mockContext = mock(Context.class);
//         StatusManager mockSM = mock(StatusManager.class);
//         when(mockContext.getStatusManager()).thenReturn(mockSM);
//         instance.setContext(mockContext);
//         // WHEN
//         instance.addError("Status manager test");
//         // THEN
//         // The real addStatus method should forward the status to the mocked manager.
//         verify(mockSM, times(1)).add(any(ErrorStatus.class));
//     }

    /**
     * Parameterized test for empty, whitespace‑only and very long messages.
     */
//     @ParameterizedTest(name = "{index} => msg=''{0}'' (len={1})")
//     @MethodSource("messageProvider")
//     void addError_variousMessages(String msg, int expectedLength) {
//         // GIVEN
//         Object declaredOrigin = new Object();
//         ContextAwareBase real = new ContextAwareBase(declaredOrigin);
//         ContextAwareBase spy = spy(real);
//         doNothing().when(spy).addStatus(any(Status.class));
//         // WHEN
//         spy.addError(msg);
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(spy, times(1)).addStatus(captor.capture());
//         Status status = captor.getValue();
//         assertTrue(status instanceof ErrorStatus);
//         ErrorStatus es = (ErrorStatus) status;
//         assertEquals(expectedLength, es.getMessage() == null ? 0 : es.getMessage().length(), "Message length should match the expected length");
//         assertSame(declaredOrigin, es.getOrigin());
//     }

    /**
     * Verify that multiple sequential calls each create a distinct {@link ErrorStatus}
     * and forward it to {@code addStatus}.
     */
//     @Test
//     void addError_multipleSequentialCalls() {
//         // GIVEN
//         Object declaredOrigin = new Object();
//         ContextAwareBase real = new ContextAwareBase(declaredOrigin);
//         ContextAwareBase spy = spy(real);
//         doNothing().when(spy).addStatus(any(Status.class));
//         // WHEN
//         spy.addError("first error");
//         spy.addError("second error");
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(spy, times(2)).addStatus(captor.capture());
//         // The captured list preserves order.
//         ErrorStatus first = (ErrorStatus) captor.getAllValues().get(0);
//         ErrorStatus second = (ErrorStatus) captor.getAllValues().get(1);
//         assertEquals("first error", first.getMessage());
//         assertEquals("second error", second.getMessage());
//         assertSame(declaredOrigin, first.getOrigin());
//         assertSame(declaredOrigin, second.getOrigin());
//     }

    /**
     * Verify that a user‑defined custom origin object is correctly stored in the created
     * {@link ErrorStatus}.
     */
//     @Test
//     void addError_customDeclaredOriginType() {
//         // GIVEN
//         class MyOrigin {
// 
//             final String name = "myOrigin";
//         }
//         MyOrigin customOrigin = new MyOrigin();
//         ContextAwareBase real = new ContextAwareBase(customOrigin);
//         ContextAwareBase spy = spy(real);
//         doNothing().when(spy).addStatus(any(Status.class));
//         // WHEN
//         spy.addError("Custom origin test");
//         // THEN
//         ArgumentCaptor<Status> captor = ArgumentCaptor.forClass(Status.class);
//         verify(spy, times(1)).addStatus(captor.capture());
//         Status status = captor.getValue();
//         assertTrue(status instanceof ErrorStatus);
//         ErrorStatus es = (ErrorStatus) status;
//         assertEquals("Custom origin test", es.getMessage());
//         assertSame(customOrigin, es.getOrigin(), "The origin must be the exact custom object supplied at construction");
//     }
}