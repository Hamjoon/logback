package ch.qos.logback.core.status;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.*;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.Arguments;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NopStatusListener_addStatusEvent_Test {

    private NopStatusListener listener;

    /**
     * Simple concrete subclass of {@link Status} used for the polymorphic test case.
     * We extend {@link ErrorStatus} (a concrete {@link Status}) so that we do not
     * have to implement the abstract members of {@link Status}.
     */
    static class MyStatus extends ErrorStatus {

        MyStatus(String msg) {
            // The second argument is the origin of the status; we do not need any
            // specific origin for the test, so we pass {@code null}.
            super(msg, null);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.
        listener = new NopStatusListener();
    }

    /**
     * Supplies the different {@link Status} inputs required by the test.
     */
    static Stream<Arguments> addStatusEventProvider() {
        // 1. null status
        Arguments caseNull = Arguments.of(null, false, "Passing a null Status should be safely ignored and not cause any exception.");
        // 2. mock Status (to verify no interaction)
        Status mockStatus = mock(Status.class);
        Arguments caseMock = Arguments.of(mockStatus, true, "A mock Status instance should be accepted and result in no interaction.");
        // 3. real Status with simple message (InfoStatus)
        Status simpleStatus = new InfoStatus("simple message", null);
        Arguments caseSimple = Arguments.of(simpleStatus, false, "A regular Status instance with a simple message should be accepted and result in no action.");
        // 4. real Status with WARN level (WarnStatus)
        Status warnStatus = new WarnStatus("warning message", null);
        Arguments caseWarn = Arguments.of(warnStatus, false, "A Status with a non‑default log level (WARN) should also be ignored without error.");
        // 5. subclass MyStatus (ErrorStatus)
        Status myStatus = new MyStatus("custom");
        Arguments caseMyStatus = Arguments.of(myStatus, false, "A subclass of Status (MyStatus) should be handled polymorphically, still resulting in no side effects.");
        return Stream.of(caseNull, caseMock, caseSimple, caseWarn, caseMyStatus);
    }

    @Test
    void addStatusEvent_shouldDoNothing_andNotInteractWithStatus() {
        // given: a mock Status instance
        Status mockStatus = mock(Status.class);
        // when: the method under test is invoked
        assertDoesNotThrow(() -> listener.addStatusEvent(mockStatus));
        // then: verify that the mock was not interacted with
        verifyNoInteractions(mockStatus);
    }

    /**
     * Parameterized test covering all cases described in the JSON test matrix.
     *
     * <p>Each argument consists of:
     * <ul>
     *   <li>a {@link Status} instance (or {@code null})</li>
     *   <li>a {@code boolean} indicating whether the instance is a Mockito mock
     *       (used to decide whether {@link Mockito#verifyNoInteractions(Object)} can be applied)</li>
     *   <li>a description for readability (used only in the test name)</li>
     * </ul>
     */
    @ParameterizedTest(name = "{2}")
    @MethodSource("addStatusEventProvider")
    void addStatusEvent_variousInputs_noExceptionAndNoInteraction(Status status, boolean isMock, String description) {
        // when: invoke the method under test
        assertDoesNotThrow(() -> listener.addStatusEvent(status), "Method should not throw for: " + description);
        // then: if the argument is a mock, verify that no interaction happened
        if (isMock && status != null) {
            verifyNoInteractions(status);
        }
        // For real instances (or null) there is nothing to verify beyond the absence of exceptions.
    }
}
