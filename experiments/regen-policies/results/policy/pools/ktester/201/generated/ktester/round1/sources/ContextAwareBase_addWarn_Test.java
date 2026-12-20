package ch.qos.logback.core.spi;

import ch.qos.logback.core.status.WarnStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_addWarn_Test {

    private TestableContextAwareBase testInstance;

    private final Object origin = new Object();

    private static final Object ORIGIN = new Object();

    /**
     * Simple concrete subclass that captures the {@link Status} passed to
     * {@code addStatus} and allows us to control the value returned by
     * {@code getDeclaredOrigin()}.
     */
    private static class TestableContextAwareBase extends ContextAwareBase {

        private final Object declaredOrigin;

        private Status capturedStatus;

        TestableContextAwareBase(Object declaredOrigin) {
            // In the real Logback source there is a protected constructor that
            // accepts the origin.  If such a constructor is not present we fall
            // back to the default constructor and store the origin manually.
            this.declaredOrigin = declaredOrigin;
        }

        @Override
        protected Object getDeclaredOrigin() {
            return declaredOrigin;
        }

        @Override
        public void addStatus(Status status) {
            this.capturedStatus = status;
        }

        Status getCapturedStatus() {
            return capturedStatus;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create an instance with the default (non‑null) origin.
        testInstance = new TestableContextAwareBase(origin);
    }

    @AfterEach
    void teardownAfterEach() {
        testInstance = null;
        // help GC
        testInstance = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> warnMessageProvider() {
        return Stream.of(// normal non‑null message
        org.junit.jupiter.params.provider.Arguments.of("Simple warning message", ORIGIN), // empty string
        org.junit.jupiter.params.provider.Arguments.of("", ORIGIN), // null message
        org.junit.jupiter.params.provider.Arguments.of(null, ORIGIN), // special characters
        org.junit.jupiter.params.provider.Arguments.of("Message with special chars !@#$%^&*()", ORIGIN), // origin is null (we will replace the test instance)
        org.junit.jupiter.params.provider.Arguments.of("Origin‑null test", null));
    }

    @Test
    void addWarn_createsWarnStatusWithCorrectMessageAndOrigin() {
        String warningMessage = "sample warning";
        testInstance.addWarn(warningMessage);
        Status status = testInstance.getCapturedStatus();
        assertNotNull(status, "addStatus should have been called with a non‑null Status");
        // verify that the created status is a WarnStatus
        assertTrue(status instanceof WarnStatus, "addWarn should create a WarnStatus");
        WarnStatus warnStatus = (WarnStatus) status;
        assertEquals(warningMessage, warnStatus.getMessage(), "WarnStatus should contain the message passed to addWarn");
        // the default instance created in @BeforeEach uses 'origin' as its declared origin
        assertSame(origin, warnStatus.getOrigin(), "WarnStatus should contain the declared origin object");
    }

    @ParameterizedTest(name = "[{index}] msg=''{0}'', expectedOrigin={1}")
    @MethodSource("warnMessageProvider")
    void addWarn_behaviour(String msg, Object expectedOrigin) {
        /*
         * The default instance (created in @BeforeEach) uses {@code origin} as its
         * declared origin. For the parameterized test we need the instance to have
         * the origin that the test case expects:
         *   – ORIGIN  → create a new instance with ORIGIN
         *   – null    → create a new instance with null
         *   – otherwise (i.e., the default case) keep the instance created by @BeforeEach.
         */
        if (expectedOrigin == ORIGIN) {
            testInstance = new TestableContextAwareBase(ORIGIN);
        } else if (expectedOrigin == null) {
            testInstance = new TestableContextAwareBase(null);
        }
        // WHEN: invoke the method under test
        testInstance.addWarn(msg);
        // THEN: a WarnStatus must have been captured
        Status captured = testInstance.getCapturedStatus();
        assertNotNull(captured, "addStatus should have been called with a non‑null Status");
        assertTrue(captured instanceof WarnStatus, "The status created by addWarn should be an instance of WarnStatus");
        WarnStatus warnStatus = (WarnStatus) captured;
        // Verify the message (null is allowed)
        assertEquals(msg, warnStatus.getMessage(), "WarnStatus should contain the exact message passed to addWarn");
        // Verify the origin object
        assertSame(expectedOrigin, warnStatus.getOrigin(), "WarnStatus should contain the expected declared origin");
    }
}
