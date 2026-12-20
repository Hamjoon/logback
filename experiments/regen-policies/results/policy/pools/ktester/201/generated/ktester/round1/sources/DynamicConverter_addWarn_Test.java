package ch.qos.logback.core.pattern;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.List;
import java.util.stream.Stream;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.ContextBase;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_addWarn_Test {

    private TestDynamicConverter converter;

    /**
     * Mocked {@link ContextAwareBase} that will receive the delegated call.
     */
    @Mock
    private ContextAwareBase mockCab;

    /**
     * Holds the original {@code cab} instance so we can restore it after each test.
     */
    private ContextAwareBase originalCab;

    /**
     * Minimal concrete implementation of the abstract {@link DynamicConverter}
     * so that we can instantiate it in the tests.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            // No conversion logic needed for this test.
            return null;
        }
    }

    /**
     * Simple holder used by the lambda in {@link #behaviorTestCases()} to obtain a
     * reference to the current test instance.  This mirrors the original intent
     * of the missing {@code TestInfoHolder} class.
     */
    private static class TestInfoHolder {

        static final TestInfoHolder INSTANCE = new TestInfoHolder();

        DynamicConverter_addWarn_Test testInstance;
    }

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the concrete converter.
        converter = new TestDynamicConverter();
        try {
            // Access the private {@code cab} field of DynamicConverter.
            Field cabField = DynamicConverter.class.getDeclaredField("cab");
            cabField.setAccessible(true);
            originalCab = (ContextAwareBase) cabField.get(converter);
            // Create a *real* ContextAwareBase, then spy it so that we can both
            // verify interactions and let the real implementation store Status objects.
            ContextAwareBase realCab = new ContextAwareBase(converter);
            // Give the ContextAwareBase a proper Context (which provides a StatusManager).
            ContextBase ctx = new ContextBase();
            realCab.setContext(ctx);
            mockCab = spy(realCab);
            // Replace the original instance with our spy.
            cabField.set(converter, mockCab);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to inject spy ContextAwareBase: " + e.getMessage());
        }
        // Store a reference to this test instance for use inside lambdas.
        TestInfoHolder.INSTANCE.testInstance = this;
    }

    @AfterEach
    void teardownAfterEach() {
        // Restore the original ContextAwareBase to avoid side‑effects for other tests.
        try {
            Field cabField = DynamicConverter.class.getDeclaredField("cab");
            cabField.setAccessible(true);
            cabField.set(converter, originalCab);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            // If restoration fails we simply log the problem; the test suite will still finish.
            e.printStackTrace();
        }
    }

    /**
     * Retrieves the list of {@link Status} objects stored inside the spied {@code cab}.
     */
    private List<Status> getStatuses() {
        // ContextAwareBase exposes its StatusManager via getStatusManager().
        StatusManager sm = mockCab.getStatusManager();
        assertNotNull(sm, "StatusManager should not be null");
        return sm.getCopyOfStatusList();
    }

    /**
     * Supplies arguments for the behavior group.
     */
    private static Stream<Arguments> behaviorTestCases() {
        return Stream.of(// Simple non‑empty warning
        Arguments.of("Simple warning message", "Simple warning message", null), // Empty string
        Arguments.of("Empty string warning", "", null), // Null message
        Arguments.of("Null message warning", null, null), // Multiple successive calls – custom assertion checks ordering & count
        Arguments.of("Multiple successive warnings", "First warning", (Runnable) () -> {
            DynamicConverter_addWarn_Test testInstance = TestInfoHolder.INSTANCE.testInstance;
            testInstance.converter.addWarn("Second warning");
            verify(testInstance.mockCab, times(1)).addWarn("Second warning");
            List<Status> statuses = testInstance.getStatuses();
            assertEquals(2, statuses.size(), "Two WARN statuses should be present after two calls");
            assertEquals("First warning", statuses.get(0).getMessage(), "First status message should be preserved");
            assertEquals("Second warning", statuses.get(1).getMessage(), "Second status message should be preserved");
        }));
    }

    /**
     * Supplies arguments for the edge‑case group.
     */
    private static Stream<Arguments> edgeCaseTestCases() {
        // Very long string (10,000 characters)
        StringBuilder longBuilder = new StringBuilder(10_000);
        for (int i = 0; i < 10_000; i++) {
            longBuilder.append('x');
        }
        String longString = longBuilder.toString();
        return Stream.of(Arguments.of("Extremely long warning message", longString), Arguments.of("Control characters (newline & tab)", "Line1\nLine2\tIndented"), Arguments.of("Unicode characters", "Unicode test: 測試 🚀 🌟"), Arguments.of("Formatting placeholders unchanged", "Formatting placeholder %s %d %b"), Arguments.of("Preserve leading/trailing whitespace", "   leading and trailing whitespace   "), Arguments.of("Warning after lifecycle start", "Warning after lifecycle start"), Arguments.of("Warning after lifecycle stop", "Warning after lifecycle stop"));
    }

    @Test
    void addWarn_delegatesMessageToContextAwareBase() {
        // GIVEN
        String warningMessage = "sample warning";
        // WHEN
        converter.addWarn(warningMessage);
        // THEN
        verify(mockCab, times(1)).addWarn(warningMessage);
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("behaviorTestCases")
    void addWarn_behavior(String description, String msg, Runnable additionalAssertions) {
        // WHEN
        converter.addWarn(msg);
        // THEN – verify delegation to ContextAwareBase
        verify(mockCab, times(1)).addWarn(msg);
        // THEN – verify the stored Status
        List<Status> statuses = getStatuses();
        assertEquals(1, statuses.size(), "Exactly one Status should be stored after a single addWarn call");
        Status status = statuses.get(0);
        assertEquals(Status.WARN, status.getLevel(), "Stored Status should have level WARN");
        assertEquals(msg, status.getMessage(), "Stored Status message should match the supplied message");
        assertNull(status.getThrowable(), "Stored Status should have a null throwable");
        // Additional assertions specific to the test case (e.g., multiple calls)
        if (additionalAssertions != null) {
            additionalAssertions.run();
        }
    }

    @ParameterizedTest(name = "[{index}] {0}")
    @MethodSource("edgeCaseTestCases")
    void addWarn_edgeCases(String description, String msg) {
        // WHEN
        converter.addWarn(msg);
        // THEN – verify delegation
        verify(mockCab, times(1)).addWarn(msg);
        // THEN – verify stored status
        List<Status> statuses = getStatuses();
        assertEquals(1, statuses.size(), "Exactly one Status should be stored for edge case: " + description);
        Status status = statuses.get(0);
        assertEquals(Status.WARN, status.getLevel(), "Status level must be WARN");
        assertEquals(msg, status.getMessage(), "Status message must match the supplied edge‑case string");
        assertNull(status.getThrowable(), "Throwable must be null");
    }

    @Test
    void addWarn_afterStart_storesStatus() {
        // GIVEN – start the converter
        converter.start();
        // WHEN
        converter.addWarn("Warning after lifecycle start");
        // THEN
        verify(mockCab, times(1)).addWarn("Warning after lifecycle start");
        List<Status> statuses = getStatuses();
        assertEquals(1, statuses.size(), "Status list should contain the warning added after start()");
        assertEquals("Warning after lifecycle start", statuses.get(0).getMessage(), "Message must match the one supplied after start()");
    }

    @Test
    void addWarn_afterStop_storesStatus() {
        // GIVEN – stop the converter
        converter.stop();
        // WHEN
        converter.addWarn("Warning after lifecycle stop");
        // THEN
        verify(mockCab, times(1)).addWarn("Warning after lifecycle stop");
        List<Status> statuses = getStatuses();
        assertEquals(1, statuses.size(), "Status list should contain the warning added after stop()");
        assertEquals("Warning after lifecycle stop", statuses.get(0).getMessage(), "Message must match the one supplied after stop()");
    }
}
