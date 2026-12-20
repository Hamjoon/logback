package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import static org.mockito.Mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_addWarn_Test {

    private SimpleDynamicConverter converter;

    /**
     * Mocked {@link ContextAwareBase} to verify delegation.
     */
    @Mock
    private ContextAwareBase mockCab;

    /**
     * Concrete implementation of the abstract {@link DynamicConverter}.
     * It sets up a minimal {@link ContextBase} so that a {@link StatusManager}
     * is available during the tests that use a real {@link ContextAwareBase}.
     */
    private static class SimpleDynamicConverter extends DynamicConverter<Object> {

        SimpleDynamicConverter() {
            // Initialise a context with a StatusManager so that addWarn/addError
            // actually record Status objects.
            setContext(new ContextBase());
        }

        @Override
        public String convert(Object event) {
            // No conversion logic needed for this test.
            return null;
        }
    }

    /**
     * Small immutable holder for a test input and its expected message after storage.
     */
    private static final class ArgumentsHolder {

        final String input;

        final String expected;

        ArgumentsHolder(String input, String expected) {
            this.input = input;
            this.expected = expected;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise mocks and the converter instance.
        MockitoAnnotations.openMocks(this);
        converter = new SimpleDynamicConverter();
        // Replace the real ContextAwareBase with a mock.
        // The field 'cab' has package‑private visibility, so we can assign it directly.
        converter.cab = mockCab;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid test interference.
        converter = null;
        mockCab = null;
    }

    /**
     * Returns the list of {@link Status} objects recorded by the converter's {@code cab}.
     */
    private List<Status> getRecordedStatuses() {
        StatusManager sm = converter.cab.getStatusManager();
        // If for any reason the StatusManager is null, return an empty list.
        return sm == null ? List.of() : sm.getCopyOfStatusList();
    }

    private static Stream<ArgumentsHolder> basicDelegationProvider() {
        return Stream.of(new ArgumentsHolder("Test warning", "Test warning"), new ArgumentsHolder("", ""), new ArgumentsHolder(null, null), new ArgumentsHolder("A.................................................................................................................................................................................................................................................very long warning message", "A.................................................................................................................................................................................................................................................very long warning message"), new ArgumentsHolder("   ", "   "), new ArgumentsHolder("Line1\nLine2", "Line1\nLine2"), new ArgumentsHolder("警告🚨", "警告🚨"), new ArgumentsHolder("  warning  ", "  warning  "), new ArgumentsHolder("%d %s %n", "%d %s %n"));
    }

    @Test
    void addWarn_delegatesMessageToContextAwareBase() {
        // GIVEN
        String warningMessage = "test warning";
        // WHEN
        converter.addWarn(warningMessage);
        // THEN
        verify(mockCab, times(1)).addWarn(warningMessage);
    }

    @Test
    void addWarn_delegatesNullMessage() {
        // GIVEN
        String warningMessage = null;
        // WHEN
        converter.addWarn(warningMessage);
        // THEN
        verify(mockCab, times(1)).addWarn(warningMessage);
    }

    /**
     * Verifies that a single call to {@code addWarn} creates exactly one {@link Status}
     * of level {@link Status#WARN} with the expected message.
     */
    @ParameterizedTest(name = "[{index}] msg=''{0}''")
    @MethodSource("basicDelegationProvider")
    void addWarn_createsWarnStatus(ArgumentsHolder holder) {
        // Replace the mock with a fresh real ContextAwareBase.
        converter.cab = new ContextAwareBase(converter);
        // Ensure the new ContextAwareBase has a context (status manager) set.
        // The SimpleDynamicConverter constructor already set a ContextBase,
        // but the newly created ContextAwareBase needs one as well.
        ((ContextAwareBase) converter.cab).setContext(new ContextBase());
        // WHEN
        converter.addWarn(holder.input);
        // THEN
        List<Status> statuses = getRecordedStatuses();
        assertEquals(1, statuses.size(), "Exactly one Status should be recorded after a single addWarn call.");
        Status status = statuses.get(0);
        assertEquals(Status.WARN, status.getLevel(), "The recorded Status should have level WARN.");
        assertEquals(holder.expected, status.getMessage(), "The Status message should match the input (including null/empty).");
    }

    @Test
    void addWarn_multipleCalls_accumulateStatusesInOrder() {
        // Use a real ContextAwareBase to observe accumulation.
        converter.cab = new ContextAwareBase(converter);
        ((ContextAwareBase) converter.cab).setContext(new ContextBase());
        // WHEN
        converter.addWarn("First warning");
        converter.addWarn("Second warning");
        // THEN
        List<Status> statuses = getRecordedStatuses();
        assertEquals(2, statuses.size(), "Two WARN Status objects should be present after two addWarn calls.");
        assertAll("order and content", () -> {
            Status s1 = statuses.get(0);
            assertEquals(Status.WARN, s1.getLevel());
            assertEquals("First warning", s1.getMessage());
        }, () -> {
            Status s2 = statuses.get(1);
            assertEquals(Status.WARN, s2.getLevel());
            assertEquals("Second warning", s2.getMessage());
        });
    }

    @Test
    void addWarn_afterAddError_preservesBothStatusesInCorrectOrder() {
        // Use a real ContextAwareBase.
        converter.cab = new ContextAwareBase(converter);
        ((ContextAwareBase) converter.cab).setContext(new ContextBase());
        // WHEN
        converter.addError("Fatal error");
        converter.addWarn("Second warning after error");
        // THEN
        List<Status> statuses = getRecordedStatuses();
        assertEquals(2, statuses.size(), "Both the ERROR and WARN Status objects should be recorded.");
        Status first = statuses.get(0);
        Status second = statuses.get(1);
        assertAll("first status (ERROR)", () -> assertEquals(Status.ERROR, first.getLevel(), "First status should be ERROR."), () -> assertEquals("Fatal error", first.getMessage(), "First status message should be the error message."));
        assertAll("second status (WARN)", () -> assertEquals(Status.WARN, second.getLevel(), "Second status should be WARN."), () -> assertEquals("Second warning after error", second.getMessage(), "Second status message should be the warning message."));
    }
}
