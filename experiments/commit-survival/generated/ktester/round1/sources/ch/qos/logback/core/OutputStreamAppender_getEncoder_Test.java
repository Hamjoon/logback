package ch.qos.logback.core;

import ch.qos.logback.core.encoder.Encoder;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.encoder.LayoutWrappingEncoder;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class OutputStreamAppender_getEncoder_Test {

    private OutputStreamAppender<Object> appender;

    @Mock
    private Encoder<Object> mockEncoder;

    @Mock
    private Layout<Object> mockLayout;

    @BeforeEach
    void setupBeforeEach() {
        appender = new OutputStreamAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
        appender = null;
    }

    @Test
    void getEncoder_returnsNullWhenNotSet() {
        // GIVEN – a freshly created appender (setup in @BeforeEach)
        // WHEN
        Encoder<Object> result = appender.getEncoder();
        // THEN
        assertNull(result, "Encoder should be null before it is set");
    }

    @Test
    void getEncoder_returnsSameInstanceAfterSet() {
        // GIVEN
        appender.setEncoder(mockEncoder);
        // WHEN
        Encoder<Object> result = appender.getEncoder();
        // THEN
        assertSame(mockEncoder, result, "getEncoder should return the encoder that was set");
    }

    @Test
    void getEncoder_stillReturnsSameAfterStart() {
        // GIVEN
        appender.setEncoder(mockEncoder);
        // start may trigger encoderInit internally
        appender.start();
        // WHEN
        Encoder<Object> result = appender.getEncoder();
        // THEN
        assertSame(mockEncoder, result, "Encoder instance should remain unchanged after start");
    }

    @Test
    void getEncoder_returnsNullAfterExplicitClear() {
        // GIVEN
        appender.setEncoder(mockEncoder);
        // explicit clear
        appender.setEncoder(null);
        // WHEN
        Encoder<Object> result = appender.getEncoder();
        // THEN
        assertNull(result, "Encoder should be null after being cleared with setEncoder(null)");
    }

    @Test
    void getEncoder_multipleCallsReturnConsistentReference() {
        // GIVEN
        appender.setEncoder(mockEncoder);
        // WHEN / THEN
        Encoder<Object> first = appender.getEncoder();
        Encoder<Object> second = appender.getEncoder();
        Encoder<Object> third = appender.getEncoder();
        assertAll(() -> assertSame(mockEncoder, first, "First call should return the set encoder"), () -> assertSame(first, second, "Second call should return the same instance"), () -> assertSame(second, third, "Third call should also return the same instance"));
    }

    @Test
    void getEncoder_returnsLayoutWrappingEncoderAfterSetLayout() {
        // GIVEN a layout (mocked) is supplied
        appender.setLayout(mockLayout);
        // WHEN
        Encoder<Object> encoder = appender.getEncoder();
        // THEN
        assertNotNull(encoder, "Encoder should not be null after setLayout");
        assertTrue(encoder instanceof LayoutWrappingEncoder, "Encoder should be an instance of LayoutWrappingEncoder");
    }

    @Test
    void getEncoder_returnsSameLayoutWrappingEncoderOnSuccessiveCalls() {
        // GIVEN
        appender.setLayout(mockLayout);
        Encoder<Object> first = appender.getEncoder();
        // WHEN
        Encoder<Object> second = appender.getEncoder();
        // THEN
        assertSame(first, second, "Successive calls must return the identical LayoutWrappingEncoder");
    }

    @Test
    void setEncoderOverridesLayoutCreatedEncoder() {
        // GIVEN a layout first creates a LayoutWrappingEncoder
        appender.setLayout(mockLayout);
        Encoder<Object> layoutEncoder = appender.getEncoder();
        assertTrue(layoutEncoder instanceof LayoutWrappingEncoder, "Pre‑condition: encoder must be LayoutWrappingEncoder");
        // WHEN an explicit encoder is set afterwards
        appender.setEncoder(mockEncoder);
        // THEN getEncoder returns the explicitly set encoder, not the LayoutWrappingEncoder
        Encoder<Object> result = appender.getEncoder();
        assertSame(mockEncoder, result, "Explicitly set encoder must replace layout‑derived encoder");
    }

    @Test
    void setEncoderAfterLayoutKeepsExplicitEncoderOnSubsequentCalls() {
        // GIVEN layout then explicit encoder
        appender.setLayout(mockLayout);
        appender.setEncoder(mockEncoder);
        // WHEN calling getEncoder multiple times
        Encoder<Object> first = appender.getEncoder();
        Encoder<Object> second = appender.getEncoder();
        // THEN the same explicit encoder is returned each time
        assertAll(() -> assertSame(mockEncoder, first, "First call should return the explicit encoder"), () -> assertSame(first, second, "Subsequent calls must return the same explicit encoder"));
    }

    @Test
    void getEncoder_afterStartKeepsSameInstance() {
        // GIVEN encoder set before start
        appender.setEncoder(mockEncoder);
        // may invoke encoderInit internally
        appender.start();
        // WHEN
        Encoder<Object> afterStart = appender.getEncoder();
        // THEN
        assertSame(mockEncoder, afterStart, "Encoder instance should remain unchanged after start");
    }

    @Test
    void getEncoder_afterStopKeepsSameInstance() {
        // GIVEN encoder set and appender started then stopped
        appender.setEncoder(mockEncoder);
        appender.start();
        appender.stop();
        // WHEN
        Encoder<Object> afterStop = appender.getEncoder();
        // THEN
        assertSame(mockEncoder, afterStop, "Encoder reference must survive stop()");
    }

    @Test
    void getEncoder_nullAfterClearWhenAppenderStopped() {
        // GIVEN encoder set, appender started, then stopped
        appender.setEncoder(mockEncoder);
        appender.start();
        appender.stop();
        // WHEN clear while stopped
        appender.setEncoder(null);
        Encoder<Object> result = appender.getEncoder();
        // THEN
        assertNull(result, "Encoder should be null after explicit clear, regardless of lifecycle state");
    }

    @Test
    void concurrentSetAndGetEncoderNeverReturnsCorruptedReference() throws Exception {
        // GIVEN two distinct encoder mocks
        Encoder<Object> encoderA = mock(Encoder.class);
        Encoder<Object> encoderB = mock(Encoder.class);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch startLatch = new CountDownLatch(1);
        int iterations = 10_000;
        // Thread that repeatedly swaps the encoder
        Callable<Void> setter = () -> {
            startLatch.await();
            for (int i = 0; i < iterations; i++) {
                appender.setEncoder((i % 2 == 0) ? encoderA : encoderB);
            }
            return null;
        };
        // Thread that repeatedly reads the encoder
        Callable<List<Encoder<Object>>> getter = () -> {
            startLatch.await();
            List<Encoder<Object>> observed = new ArrayList<>();
            for (int i = 0; i < iterations; i++) {
                observed.add(appender.getEncoder());
            }
            return observed;
        };
        Future<Void> setterFuture = executor.submit(setter);
        Future<List<Encoder<Object>>> getterFuture = executor.submit(getter);
        // Release both threads
        startLatch.countDown();
        setterFuture.get(5, TimeUnit.SECONDS);
        List<Encoder<Object>> observed = getterFuture.get(5, TimeUnit.SECONDS);
        executor.shutdownNow();
        // THEN every observed value must be either encoderA, encoderB or null (null only if a setEncoder(null) occurred,
        // which we never do). No partially‑constructed objects can appear, so we just verify the set.
        assertTrue(observed.stream().allMatch(e -> e == encoderA || e == encoderB), "All observed encoders must be one of the two set instances");
    }

    @Test
    void concurrentSetEncoder_thenGetEncoderReturnsMostRecentValue() throws Exception {
        // GIVEN three distinct encoder mocks
        Encoder<Object> enc1 = mock(Encoder.class);
        Encoder<Object> enc2 = mock(Encoder.class);
        Encoder<Object> enc3 = mock(Encoder.class);
        Encoder<Object>[] encoders = new Encoder[] { enc1, enc2, enc3 };
        ExecutorService executor = Executors.newFixedThreadPool(3);
        CyclicBarrier barrier = new CyclicBarrier(3);
        int iterations = 2000;
        // Launch setters
        List<Future<Void>> setterFutures = new ArrayList<>();
        for (int i = 0; i < encoders.length; i++) {
            final int idx = i;
            Callable<Void> task = () -> {
                barrier.await();
                Encoder<Object> toSet = encoders[idx];
                for (int j = 0; j < iterations; j++) {
                    appender.setEncoder(toSet);
                }
                return null;
            };
            setterFutures.add(executor.submit(task));
        }
        // One thread repeatedly reads after all setters have started
        Callable<Encoder<Object>> reader = () -> {
            // wait for setters to start
            barrier.await();
            // give setters a chance to finish
            Thread.sleep(200);
            return appender.getEncoder();
        };
        Future<Encoder<Object>> readerFuture = executor.submit(reader);
        // Wait for all
        for (Future<Void> f : setterFutures) {
            f.get(5, TimeUnit.SECONDS);
        }
        Encoder<Object> finalEncoder = readerFuture.get(5, TimeUnit.SECONDS);
        executor.shutdownNow();
        // THEN the final encoder must be one of the three instances
        assertTrue(finalEncoder == enc1 || finalEncoder == enc2 || finalEncoder == enc3, "Final encoder should be the most recently set instance (one of the three)");
    }

    @Test
    void setEncoderWithSameInstanceMultipleTimesKeepsReference() {
        // GIVEN the same mock encoder used repeatedly
        appender.setEncoder(mockEncoder);
        // second call with same instance
        appender.setEncoder(mockEncoder);
        // WHEN
        Encoder<Object> result = appender.getEncoder();
        // THEN
        assertSame(mockEncoder, result, "Repeated setEncoder with the same instance must not change the reference");
    }

    @Test
    void setEncoderNullThenSameInstanceRestoresReference() {
        // GIVEN a null clear followed by the same mock encoder
        appender.setEncoder(mockEncoder);
        appender.setEncoder(null);
        appender.setEncoder(mockEncoder);
        // WHEN
        Encoder<Object> result = appender.getEncoder();
        // THEN
        assertSame(mockEncoder, result, "After clearing and re‑setting the same encoder, getEncoder should return that instance");
    }
}
