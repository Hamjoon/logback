package ch.qos.logback.core.spi;

import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_addInfo_2_Test implements ContextAware {

    private TestableContextAwareBase testable;

    /**
     * The Logback context – not used by the tests but required by the interface.
     */
    private Context context;

    /**
     * The object that should be recorded as the origin of all {@link Status}
     * instances created by this {@code ContextAwareBase}.  For the default
     * constructor it is the instance itself; a custom origin can be supplied
     * via the protected constructor.
     */
    private Object declaredOrigin;

    /**
     * Simple concrete implementation that records the last {@link Status} passed to {@code addStatus}.
     */
    private static class TestableContextAwareBase extends ContextAwareBase {

        private Status capturedStatus;

        @Override
        public void addStatus(Status status) {
            // Record the status instead of delegating to a real StatusManager
            this.capturedStatus = status;
        }

        Status getCapturedStatus() {
            return capturedStatus;
        }
    }

    /**
     * Subclass that forces {@code getDeclaredOrigin()} to throw.
     */
    private static class ThrowingOriginContextAwareBase extends ContextAwareBase {

        @Override
        protected Object getDeclaredOrigin() {
            throw new IllegalStateException("origin failure");
        }

        @Override
        public void addStatus(Status status) {
            // not used – method will never be reached because getDeclaredOrigin fails first
        }
    }

    /**
     * Subclass that forces {@code addStatus(Status)} to throw.
     */
    private static class ThrowingAddStatusContextAwareBase extends ContextAwareBase {

        @Override
        public void addStatus(Status status) {
            throw new RuntimeException("addStatus failure");
        }
    }

    private static final class AddInfoParams {

        final String msg;

        final Throwable ex;

        AddInfoParams(String msg, Throwable ex) {
            this.msg = msg;
            this.ex = ex;
        }

        @Override
        public String toString() {
            return "msg=" + (msg == null ? "null" : "\"" + msg + "\"") + ", ex=" + (ex == null ? "null" : ex.getClass().getSimpleName());
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Use the default constructor – the declared origin will be the instance itself
        testable = new TestableContextAwareBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Nothing to clean up per‑test
        testable = null;
    }

    private static Stream<AddInfoParams> addInfoParameterProvider() {
        return Stream.of(new AddInfoParams("Test message", new RuntimeException("cause")), new AddInfoParams(null, new IllegalArgumentException("bad arg")), new AddInfoParams("Only message", null), new AddInfoParams(null, null), new AddInfoParams("", new IllegalStateException("state")));
    }

    /**
     * Returns the origin that should be attached to newly created {@link Status}
     * objects.
     *
     * @return the declared origin
     */
    protected Object getDeclaredOrigin() {
        return declaredOrigin;
    }

    @Test
    void addInfo_withMessageAndThrowable_createsInfoStatus_withCorrectData() {
        // GIVEN
        String message = "sample info message";
        RuntimeException cause = new RuntimeException("root cause");
        // WHEN
        testable.addInfo(message, cause);
        // THEN
        Status status = testable.getCapturedStatus();
        assertNotNull(status, "addStatus should have been called with a Status instance");
        assertTrue(status instanceof InfoStatus, "The created status must be an InfoStatus");
        InfoStatus infoStatus = (InfoStatus) status;
        assertEquals(message, infoStatus.getMessage(), "Message stored in InfoStatus is wrong");
        assertEquals(cause, infoStatus.getThrowable(), "Throwable stored in InfoStatus is wrong");
        // declaredOrigin for the default constructor is the instance itself
        assertEquals(testable, infoStatus.getOrigin(), "Origin stored in InfoStatus is wrong");
    }

    @Test
    void addInfo_whenDeclaredOriginProvided_usesProvidedOrigin() {
        // GIVEN
        ContextAware declaredOrigin = org.mockito.Mockito.mock(ContextAware.class);
        TestableContextAwareBase custom = new TestableContextAwareBase() {

            {
                // replace the default declaredOrigin with the mock via reflection
                try {
                    java.lang.reflect.Field f = ContextAwareBase.class.getDeclaredField("declaredOrigin");
                    f.setAccessible(true);
                    f.set(this, declaredOrigin);
                } catch (Exception e) {
                    throw new RuntimeException(e);
                }
            }
        };
        String msg = "another info";
        IllegalStateException ex = new IllegalStateException("bad state");
        // WHEN
        custom.addInfo(msg, ex);
        // THEN
        Status status = custom.getCapturedStatus();
        assertNotNull(status);
        assertTrue(status instanceof InfoStatus);
        InfoStatus info = (InfoStatus) status;
        assertEquals(msg, info.getMessage());
        assertEquals(ex, info.getThrowable());
        assertEquals(declaredOrigin, info.getOrigin(), "InfoStatus should contain the declared origin supplied via constructor");
    }

    @ParameterizedTest(name = "addInfo({0})")
    @MethodSource("addInfoParameterProvider")
    void addInfo_variousParameters_createsInfoStatus_withExpectedFields(AddInfoParams params) {
        // WHEN
        testable.addInfo(params.msg, params.ex);
        // THEN
        Status status = testable.getCapturedStatus();
        assertNotNull(status, "addStatus should have been called");
        assertTrue(status instanceof InfoStatus, "Created status must be an InfoStatus");
        InfoStatus info = (InfoStatus) status;
        assertEquals(params.msg, info.getMessage(), "InfoStatus message does not match the supplied argument");
        assertEquals(params.ex, info.getThrowable(), "InfoStatus throwable does not match the supplied argument");
        assertEquals(testable, info.getOrigin(), "InfoStatus origin should be the instance's declaredOrigin");
    }

    @Test
    void addInfo_whenGetDeclaredOriginThrows_propagatesException() {
        // GIVEN
        ThrowingOriginContextAwareBase broken = new ThrowingOriginContextAwareBase();
        // WHEN / THEN
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> broken.addInfo("Test message", new RuntimeException("cause")), "addInfo should propagate exception from getDeclaredOrigin");
        assertEquals("origin failure", thrown.getMessage());
    }

    @Test
    void addInfo_whenAddStatusThrows_propagatesException() {
        // GIVEN
        ThrowingAddStatusContextAwareBase broken = new ThrowingAddStatusContextAwareBase();
        // WHEN / THEN
        RuntimeException thrown = assertThrows(RuntimeException.class, () -> broken.addInfo("Another test", null), "addInfo should propagate exception from addStatus");
        assertEquals("addStatus failure", thrown.getMessage());
    }

    @Override
    public void setContext(Context context) {
        this.context = context;
    }

    @Override
    public Context getContext() {
        return context;
    }

    @Override
    public void addStatus(Status status) {
        // In the real Logback code this forwards the status to a StatusManager.
        // For the unit‑tests we do nothing; concrete subclasses (e.g. the test
        // double) override this method to capture the status.
    }

//     @Override
//     public void addInfo(String msg) {
//         // Fixed implementation – use the declared origin.
//         // The constructor order in the Logback version used here is
//         // (String msg, Object origin, Throwable ex)
//         addStatus(new InfoStatus(msg, getDeclaredOrigin(), ex));
//     }

    /**
     * Creates an {@link InfoStatus} with the supplied message and throwable
     * and records it via {@link #addStatus(Status)}.  The origin of the status
     * is the value returned by {@link #getDeclaredOrigin()}, not {@code this}.
     *
     * @param msg the informational message
     * @param ex  an optional {@link Throwable} associated with the message
     */
//     @Override
//     public void addInfo(String msg, Throwable ex) {
//         // Fixed implementation – use the declared origin.
//         addStatus(new InfoStatus(msg, ex, getDeclaredOrigin()));
//     }

    @Override
    public void addWarn(String msg) {
        addWarn(msg, null);
    }

    @Override
    public void addWarn(String msg, Throwable ex) {
        // No warning‑specific behaviour needed for these tests.
    }

    @Override
    public void addError(String msg) {
        addError(msg, null);
    }

    @Override
    public void addError(String msg, Throwable ex) {
        // No error‑specific behaviour needed for these tests.
    }
}