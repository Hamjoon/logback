package ch.qos.logback.core.joran.event;

import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.ContextAwareImpl;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.lang.reflect.Field;
import java.util.stream.Stream;
import static org.mockito.Mockito.*;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class SaxEventRecorder_addInfo_2_Test {

    private ContextBase context;

    private SaxEventRecorder recorder;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh Context and SaxEventRecorder for each test
        context = new ContextBase();
        recorder = new SaxEventRecorder(context);
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC – not strictly required
        recorder = null;
        context = null;
    }

    /**
     * Supplies the argument combinations for {@link #addInfo_delegatesCorrectly}.
     */
    private static Stream<Arguments> provideDelegationCases() {
        return Stream.of(// normal non‑null arguments
        Arguments.of("Initialization complete", new IllegalArgumentException("Invalid argument")), // null throwable
        Arguments.of("Null exception test", null), // null message
        Arguments.of(null, new RuntimeException("Runtime failure")), // both null
        Arguments.of(null, null), // special characters and Unicode
        Arguments.of("Message with special chars \n \t \u2603", new Exception("Exception with Unicode \u00A9")));
    }

    /**
     * Replaces the {@code contextAwareImpl} field of the given recorder with the supplied
     * implementation (which may be a mock or {@code null}).  The field is private and final,
     * therefore we make it accessible via reflection.
     *
     * @param recorder the instance whose field is to be modified
     * @param impl     the implementation to inject (may be {@code null})
     * @throws Exception if reflection fails
     */
    private static void injectContextAwareImpl(SaxEventRecorder recorder, ContextAwareImpl impl) throws Exception {
        Field field = SaxEventRecorder.class.getDeclaredField("contextAwareImpl");
        field.setAccessible(true);
        // In modern JDKs we can directly set a final instance field via reflection after making it accessible.
        field.set(recorder, impl);
    }

    @Test
    void addInfo_delegatesToContext_andCreatesInfoStatus() {
        // given
        String msg = "test info message";
        Throwable ex = new IllegalArgumentException("cause");
        // when
        recorder.addInfo(msg, ex);
        // then
        StatusManager sm = context.getStatusManager();
        assertNotNull(sm, "StatusManager should be present");
        // The recorder adds exactly one status entry for this call
        assertEquals(1, sm.getCopyOfStatusList().size(), "Exactly one status should be recorded");
        Status status = sm.getCopyOfStatusList().get(0);
        assertEquals(Status.INFO, status.getLevel(), "Status level should be INFO");
        assertEquals(msg, status.getMessage(), "Status message should match the supplied message");
        assertSame(ex, status.getThrowable(), "Status throwable should be the same instance passed in");
    }

    /**
     * Parameterised test that covers the various combinations of null / non‑null
     * arguments described in the JSON test specification.
     */
    @ParameterizedTest(name = "[{index}] msg={0}, ex={1}")
    @MethodSource("provideDelegationCases")
    void addInfo_delegatesCorrectly(String msg, Throwable ex) throws Exception {
        // Arrange – replace the real ContextAwareImpl with a Mockito mock
        ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
        injectContextAwareImpl(recorder, mockImpl);
        // Act
        recorder.addInfo(msg, ex);
        // Assert – the mock must have been invoked exactly once with the same args
        verify(mockImpl, times(1)).addInfo(msg, ex);
    }

    /**
     * If the underlying {@code ContextAwareImpl} throws a runtime exception,
     * {@code SaxEventRecorder#addInfo} must let it propagate unchanged.
     */
    @Test
    void addInfo_propagatesRuntimeExceptionFromDelegate() throws Exception {
        // Arrange – mock that throws
        ContextAwareImpl mockImpl = mock(ContextAwareImpl.class);
        RuntimeException toThrow = new RuntimeException("inner");
        doThrow(toThrow).when(mockImpl).addInfo(anyString(), any());
        injectContextAwareImpl(recorder, mockImpl);
        // Act & Assert
        RuntimeException caught = assertThrows(RuntimeException.class, () -> recorder.addInfo("Test message", new RuntimeException("inner")));
        assertSame(toThrow, caught, "The original RuntimeException should be propagated");
    }

    /**
     * When the internal {@code contextAwareImpl} field is {@code null},
     * invoking {@code addInfo} should result in a {@link NullPointerException}.
     * The field is final, so we set it to {@code null} via reflection.
     */
    @Test
    void addInfo_throwsNPE_whenContextAwareImplIsNull() throws Exception {
        // Arrange – force the private final field to null
        injectContextAwareImpl(recorder, null);
        // Act & Assert
        assertThrows(NullPointerException.class, () -> recorder.addInfo(null, null), "Calling addInfo with a null delegate should throw NPE");
    }
}
