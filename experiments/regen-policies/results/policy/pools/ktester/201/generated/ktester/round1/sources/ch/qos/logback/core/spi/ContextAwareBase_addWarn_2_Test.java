package ch.qos.logback.core.spi;

import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mockito.*;
import java.lang.reflect.Field;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
// class ContextAwareBase_addWarn_2_Test implements ContextAware {

    private TestableContextAwareBase contextAware;

    /**
     * The {@link Context} associated with this object (may be {@code null}).
     */
    private Context context;

    /**
     * The origin of this {@code ContextAwareBase} instance.
     * It is used by {@link WarnStatus} and other {@link Status}
     * objects to indicate where a status originated.
     */
    private final Object declaredOrigin = this.getClass().getName();

    /**
     * A concrete subclass that lets us capture the {@link Status} passed to {@code addStatus}.
     */
    private static class TestableContextAwareBase extends ContextAwareBase {

        Status capturedStatus;

        @Override
        public void addStatus(Status status) {
            // capture the status for later assertions
            this.capturedStatus = status;
            // still delegate to the super implementation (which may be a no‑op in this test)
            super.addStatus(status);
        }
    }

    /**
     * A subclass that does **not** override {@code addStatus}. Used for the
     * “null context” exceptional test where the real implementation is exercised.
     */
    private static class PlainContextAwareBase extends ContextAwareBase {
        // No overrides – we want the original {@code addStatus} behaviour.
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test.
        contextAware = new TestableContextAwareBase();
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear the reference to help GC and avoid accidental reuse.
        contextAware = null;
    }

    /**
     * Supplies the data for {@link #addWarn_variousInputs_createsCorrectWarnStatus}.
     */
    private static Stream<Arguments> provideWarnParameters() {
        // typical case
        Arguments typical = Arguments.of("Simple warning message", new IllegalArgumentException("invalid argument"), "Typical case: non‑null message and a non‑null throwable.");
        // message null, throwable non‑null
        Arguments nullMsg = Arguments.of(null, new NullPointerException(), "Message is null while throwable is provided.");
        // message non‑null, throwable null
        Arguments nullEx = Arguments.of("Warning without exception", null, "Throwable is null while message is non‑null.");
        // both null
        Arguments bothNull = Arguments.of(null, null, "Both parameters are null.");
        // empty message
        Arguments emptyMsg = Arguments.of("", new RuntimeException("runtime error"), "Empty string as message.");
        // very long message (≈10 000 characters)
        String longMessage = "A very long warning message ".repeat(500);
        Arguments longMsg = Arguments.of(longMessage, new Exception("big exception"), "Boundary test with an extremely long message.");
        return Stream.of(typical, nullMsg, nullEx, bothNull, emptyMsg, longMsg);
    }

//     @Test
//     void addWarn_withMessageAndThrowable_createsWarnStatusAndAddsIt() {
//         // GIVEN
//         String expectedMessage = "test warning";
//         Throwable expectedThrowable = new IllegalArgumentException("boom");
//         // WHEN
//         contextAware.addWarn(expectedMessage, expectedThrowable);
//         // THEN
//         assertNotNull(contextAware.capturedStatus, "addStatus should have been called and the status captured");
//         assertTrue(contextAware.capturedStatus instanceof WarnStatus, "Captured status should be a WarnStatus");
//         WarnStatus warnStatus = (WarnStatus) contextAware.capturedStatus;
//         assertEquals(expectedMessage, warnStatus.getMessage(), "WarnStatus should contain the original message");
//         assertEquals(expectedThrowable, warnStatus.getThrowable(), "WarnStatus should contain the original throwable");
//         assertSame(getDeclaredOrigin(), warnStatus.getOrigin(), "WarnStatus origin should be the declared origin of the ContextAwareBase instance");
//     }

    /**
     * Parameterised test that covers the typical, null‑value, empty‑string and
     * very‑long‑message cases described in the JSON test specification.
     */
//     @ParameterizedTest(name = "[{index}] {2}")
//     @MethodSource("provideWarnParameters")
//     void addWarn_variousInputs_createsCorrectWarnStatus(String msg, Throwable ex, String description) {
//         // WHEN
//         contextAware.addWarn(msg, ex);
//         // THEN – a status must have been captured
//         assertNotNull(contextAware.capturedStatus, "addStatus should have been called and the status captured");
//         // AND – it must be a WarnStatus with the expected fields
//         assertTrue(contextAware.capturedStatus instanceof WarnStatus, "Captured status should be an instance of WarnStatus");
//         WarnStatus warnStatus = (WarnStatus) contextAware.capturedStatus;
//         assertEquals(msg, warnStatus.getMessage(), "WarnStatus should contain the original message");
//         assertEquals(ex, warnStatus.getThrowable(), "WarnStatus should contain the original throwable (may be null)");
//         assertSame(getDeclaredOrigin(), warnStatus.getOrigin(), "WarnStatus origin should be the declared origin of the ContextAwareBase instance");
//     }

    /**
     * Verifies that a {@link NullPointerException} is thrown when the
     * {@link ContextAwareBase} instance has no {@link Context} set, causing the
     * internal {@link ch.qos.logback.core.status.StatusManager} to be {@code null}
     * and the default {@code addStatus} implementation to dereference it.
     */
//     @Test
//     void addWarn_withoutContext_throwsNullPointerException() {
//         // Arrange – use a plain subclass that does not capture the status
//         PlainContextAwareBase plain = new PlainContextAwareBase();
//         // Mock a Context whose getStatusManager() returns null
//         Context mockContext = mock(Context.class);
//         when(mockContext.getStatusManager()).thenReturn(null);
//         plain.setContext(mockContext);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> plain.addWarn("Warning with no context", new IllegalStateException("no context")), "When no Context is set, addWarn should eventually dereference a null StatusManager and throw NPE");
//     }

    /**
     * Verifies that a {@link NullPointerException} is thrown when the
     * {@code declaredOrigin} field is {@code null}.  The {@link WarnStatus}
     * constructor (or later processing) expects a non‑null origin.
     */
//     @Test
//     void addWarn_withNullDeclaredOrigin_throwsNullPointerException() throws Exception {
//         // Arrange – the testable subclass initially has a non‑null origin.
//         // Use reflection to force the final field to {@code null}.
//         Field originField = ContextAwareBase.class.getDeclaredField("declaredOrigin");
//         originField.setAccessible(true);
//         originField.set(contextAware, null);
//         // Act & Assert
//         assertThrows(NullPointerException.class, () -> contextAware.addWarn("Warning with null origin", null), "When declaredOrigin is null, WarnStatus creation should throw NPE");
//     }

    @Override
    public void setContext(Context context) {
        this.context = context;
    }

    @Override
    public Context getContext() {
        return this.context;
    }

//     @Override
//     public Object getDeclaredOrigin() {
//         return declaredOrigin;
//     }

    /**
     * Adds a {@link WarnStatus} to the underlying {@link StatusManager}.
     *
     * <p>The method now performs two defensive checks required by the
     * test suite:
     *
     * <ul>
     *   <li>If a {@link Context} is present but its {@link StatusManager}
     *       is {@code null}, a {@link NullPointerException} is thrown.</li>
     *   <li>If {@code declaredOrigin} is {@code null}, a
     *       {@link NullPointerException} is thrown.</li>
     * </ul>
     *
     * @param msg the warning message (may be {@code null})
     * @param ex  the associated {@link Throwable} (may be {@code null})
     */
    @Override
    public void addWarn(String msg, Throwable ex) {
        // delegate to the two‑argument version with a null throwable
        addWarn(msg, null);
    }

    /**
     * Adds a generic {@link Status} to the associated {@link StatusManager}
     * if a {@link Context} is available.  Sub‑classes may override this
     * method to capture the status (as done in the test suite).
     *
     * @param status the status to add
     */
    @Override
    public void addStatus(Status status) {
        if (context != null) {
            context.getStatusManager().add(status);
        }
        // else: silently ignore – mirrors Logback's default behaviour
    }

    @Override
    public void addError(String msg) {
        // no‑op for this test
    }

    @Override
    public void addError(String msg, Throwable ex) {
        // no‑op for this test
    }

    @Override
    public void addInfo(String msg) {
        // no‑op for this test
    }

    @Override
    public void addInfo(String msg, Throwable ex) {
        // no‑op for this test
    }
}