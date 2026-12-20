package ch.qos.logback.core.spi;

import ch.qos.logback.core.status.InfoStatus;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.junit.jupiter.params.provider.Arguments.arguments;

@ExtendWith(MockitoExtension.class)
class ContextAwareBase_addInfo_Test {

    private TestableContextAwareBase subject;

    /**
     * Simple concrete subclass that records the status passed to {@code addStatus}.
     */
    private static class TestableContextAwareBase extends ContextAwareBase {

        private Status capturedStatus;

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
        subject = new TestableContextAwareBase();
    }

    @AfterEach
    void teardownAfterEach() {
        subject = null;
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> addInfoParameters() {
        return Stream.of(arguments("Normal message", null, "non‑null message, default origin"), arguments(null, null, "null message, default origin"), arguments("Message with null origin", null, "non‑null message, explicit null origin"), arguments("", null, "empty string message, default origin"));
    }

    @Test
    void addInfo_shouldCreateInfoStatusWithMessageAndOrigin() {
        String testMessage = "test info message";
        subject.addInfo(testMessage);
        Status status = subject.getCapturedStatus();
        assertNotNull(status, "addStatus should have been called with a non‑null Status");
        assertTrue(status instanceof InfoStatus, "The created Status must be an instance of InfoStatus");
        assertEquals(testMessage, status.getMessage(), "InfoStatus message must match the supplied string");
        assertSame(subject, status.getOrigin(), "InfoStatus origin should be the ContextAwareBase instance itself");
    }

    @ParameterizedTest(name = "[{index}] {2}")
    @MethodSource("addInfoParameters")
    void addInfo_behavesCorrectly(String msg, Object originToSet, String description) throws Exception {
        // ------------------------------------------------------------
        // GIVEN – optionally replace the final declaredOrigin field via reflection
        // ------------------------------------------------------------
        if (originToSet != null) {
            // The field is final, but we can still modify it for testing purposes.
            Field originField = ContextAwareBase.class.getDeclaredField("declaredOrigin");
            originField.setAccessible(true);
            originField.set(subject, originToSet);
        }
        // ------------------------------------------------------------
        // WHEN – invoke the method under test
        // ------------------------------------------------------------
        subject.addInfo(msg);
        // ------------------------------------------------------------
        // THEN – capture and verify the created Status
        // ------------------------------------------------------------
        Status captured = subject.getCapturedStatus();
        assertNotNull(captured, "addStatus should have been called with a non‑null Status");
        assertTrue(captured instanceof InfoStatus, "The created Status must be an instance of InfoStatus");
        // Message verification (null is allowed)
        assertEquals(msg, captured.getMessage(), "InfoStatus message must match the supplied value");
        // Origin verification
        Object expectedOrigin = (originToSet != null) ? originToSet : subject;
        assertSame(expectedOrigin, captured.getOrigin(), "InfoStatus origin should match the declaredOrigin field");
    }
}
