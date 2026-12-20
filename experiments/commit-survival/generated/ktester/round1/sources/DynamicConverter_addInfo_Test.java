package ch.qos.logback.core.pattern;

import ch.qos.logback.core.spi.ContextAwareBase;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.status.Status;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import org.mockito.ArgumentCaptor;
import org.mockito.InOrder;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class DynamicConverter_addInfo_Test {

    private TestDynamicConverter converter;

    private ContextAwareBase spyCab;

    /**
     * Concrete implementation of the abstract DynamicConverter for testing purposes.
     */
    private static class TestDynamicConverter extends DynamicConverter<Object> {

        @Override
        public String convert(Object event) {
            // No conversion needed for the addInfo test.
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Instantiate the concrete converter.
        converter = new TestDynamicConverter();
        // Replace the internal ContextAwareBase (cab) with a Mockito spy so we can verify delegation.
        ContextAwareBase realCab = new ContextAwareBase(converter);
        spyCab = Mockito.spy(realCab);
        // `cab` has package‑private visibility, therefore we can assign it directly.
        converter.cab = spyCab;
    }

    @AfterEach
    void teardownAfterEach() {
        // Clear references to help GC and avoid interference between tests.
        converter = null;
        spyCab = null;
    }

    private static Stream<Arguments> typicalMessages() {
        return Stream.of(Arguments.of("Simple info message"), // empty string
        Arguments.of(""), // whitespace preserved
        Arguments.of("   leading and trailing spaces   "));
    }

    private static Stream<Arguments> unicodeMessages() {
        return Stream.of(Arguments.of("Unicode test: 測試, 😊, ©, 😀"), Arguments.of("Control chars:\n\t\r\b\f"), Arguments.of("Format placeholders: %d %s %n %% "));
    }

    @Test
    void addInfo_delegatesToContextAwareBase() {
        // GIVEN
        String message = "sample info message";
        // WHEN
        converter.addInfo(message);
        // THEN
        verify(spyCab, times(1)).addInfo(message);
        // Ensure no other unexpected interactions.
        verifyNoMoreInteractions(spyCab);
    }

    /* --------------------------------------------------------------
     *  Typical usage – parameterised tests for ordinary strings.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] msg=''{0}''")
    @MethodSource("typicalMessages")
    void addInfo_typicalUsage_delegates(String msg) {
        // WHEN
        converter.addInfo(msg);
        // THEN
        verify(spyCab, times(1)).addInfo(msg);
        verifyNoMoreInteractions(spyCab);
    }

    /* --------------------------------------------------------------
     *  Edge / exceptional cases.
     * -------------------------------------------------------------- */
    @Test
    void addInfo_nullMessage_isHandledGracefully() {
        // WHEN
        assertDoesNotThrow(() -> converter.addInfo(null));
        // THEN
        verify(spyCab, times(1)).addInfo(isNull());
        verifyNoMoreInteractions(spyCab);
    }

    @Test
    void addInfo_veryLongMessage_isForwardedWithoutTruncation() {
        // GIVEN a 10 000‑character string
        String longMsg = "x".repeat(10_000);
        // WHEN
        converter.addInfo(longMsg);
        // THEN
        verify(spyCab, times(1)).addInfo(longMsg);
        verifyNoMoreInteractions(spyCab);
    }

    /* --------------------------------------------------------------
     *  Lifecycle interaction – start / stop should not affect delegation.
     * -------------------------------------------------------------- */
    @Test
    void addInfo_beforeStart_isDelegated() {
        // Converter has not been started.
        converter.addInfo("Info before start");
        verify(spyCab, times(1)).addInfo("Info before start");
        verifyNoMoreInteractions(spyCab);
    }

    @Test
    void addInfo_afterStop_isDelegated() {
        // Start and then stop the converter.
        converter.start();
        converter.stop();
        converter.addInfo("Info after stop");
        verify(spyCab, times(1)).addInfo("Info after stop");
        verifyNoMoreInteractions(spyCab);
    }

    /* --------------------------------------------------------------
     *  Multiple invocations – order preservation.
     * -------------------------------------------------------------- */
    @Test
    void addInfo_multipleCalls_preserveOrder() {
        // GIVEN a sequence of messages
        List<String> msgs = List.of("First message", "Second message", "Third message");
        // WHEN: invoke addInfo for each message
        msgs.forEach(converter::addInfo);
        // THEN: verify order using InOrder
        InOrder inOrder = inOrder(spyCab);
        msgs.forEach(msg -> inOrder.verify(spyCab).addInfo(msg));
        verifyNoMoreInteractions(spyCab);
    }

    /* --------------------------------------------------------------
     *  Special characters and Unicode handling.
     * -------------------------------------------------------------- */
    @ParameterizedTest(name = "[{index}] msg=''{0}''")
    @MethodSource("unicodeMessages")
    void addInfo_specialCharacters_arePreserved(String msg) {
        // WHEN
        converter.addInfo(msg);
        // THEN
        verify(spyCab, times(1)).addInfo(msg);
        verifyNoMoreInteractions(spyCab);
    }

    /* --------------------------------------------------------------
     *  Concurrency – ensure thread‑safety of addInfo.
     * -------------------------------------------------------------- */
    @Test
    void addInfo_concurrentInvocations_allMessagesRecorded() throws Exception {
        final int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        List<String> expectedMessages = new CopyOnWriteArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            final String msg = "Concurrent message " + i;
            expectedMessages.add(msg);
            executor.submit(() -> {
                try {
                    // ensure all threads start together
                    startLatch.await();
                    converter.addInfo(msg);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // Release all threads
        startLatch.countDown();
        // Wait for completion
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads did not finish in time");
        executor.shutdownNow();
        // Capture all messages passed to the spy
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(spyCab, times(threadCount)).addInfo(captor.capture());
        List<String> actualMessages = captor.getAllValues();
        // Verify that every expected message appears exactly once (order not guaranteed)
        assertTrue(actualMessages.containsAll(expectedMessages), "All concurrent messages should be recorded");
        assertEquals(threadCount, actualMessages.size(), "No extra messages should be recorded");
        verifyNoMoreInteractions(spyCab);
    }

    @Test
    void addInfo_rapidFire_thousandCalls_noException() {
        final int iterations = 1000;
        String msg = "Rapid fire";
        // WHEN: invoke addInfo many times in a tight loop
        for (int i = 0; i < iterations; i++) {
            converter.addInfo(msg);
        }
        // THEN: verify exact number of delegations
        verify(spyCab, times(iterations)).addInfo(msg);
        verifyNoMoreInteractions(spyCab);
    }
}
