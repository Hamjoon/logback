package ch.qos.logback.core.rolling;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mockito;
import org.mockito.MockSettings;
import static org.mockito.Mockito.withSettings;

@ExtendWith(MockitoExtension.class)
class DefaultTimeBasedFileNamingAndTriggeringPolicy_toString_Test implements Serializable {

    private DefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policy;

    private static final long serialVersionUID = 1L;

    /**
     * A serializable subclass used only for the tests.
     */
    private static class SerializableDefaultTimeBasedFileNamingAndTriggeringPolicy<E> extends DefaultTimeBasedFileNamingAndTriggeringPolicy<E> implements Serializable {

        private static final long serialVersionUID = 1L;
    }

    @BeforeEach
    void setupBeforeEach() {
        // instantiate the serializable subclass
        policy = new SerializableDefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        // create a serializable mock of TimeBasedRollingPolicy and inject it.
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mockTbrp = Mockito.mock(TimeBasedRollingPolicy.class, withSettings().serializable());
        // The base class provides a setter for the rolling policy.
        policy.setTimeBasedRollingPolicy(mockTbrp);
    }

    @AfterEach
    void teardownAfterEach() {
        policy = null;
    }

    public void start() {
    }

    public boolean isTriggeringEvent(Object event, Object parent) {
        return false;
    }

    @Test
    void toStringShouldReturnExpectedConstant() {
        // When
        String result = policy.toString();
        // Then
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy", result, "toString() should return the fully‑qualified class identifier");
    }

    @Test
    void toStringShouldBeIdenticalForMultipleInstances() {
        SerializableDefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policyA = new SerializableDefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        SerializableDefaultTimeBasedFileNamingAndTriggeringPolicy<Object> policyB = new SerializableDefaultTimeBasedFileNamingAndTriggeringPolicy<>();
        // both need a (serializable) mock rolling policy to avoid NPE on start()
        @SuppressWarnings("unchecked")
        TimeBasedRollingPolicy<Object> mock = Mockito.mock(TimeBasedRollingPolicy.class, withSettings().serializable());
        policyA.setTimeBasedRollingPolicy(mock);
        policyB.setTimeBasedRollingPolicy(mock);
        assertEquals(policyA.toString(), policyB.toString(), "Each independent instance must return the same constant identifier");
    }

    @Test
    void toStringShouldRemainConstantAfterSerialization() throws IOException, ClassNotFoundException {
        // Serialize the policy instance
        byte[] serialized;
        try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ObjectOutputStream oos = new ObjectOutputStream(baos)) {
            oos.writeObject(policy);
            serialized = baos.toByteArray();
        }
        // Deserialize back
        SerializableDefaultTimeBasedFileNamingAndTriggeringPolicy<Object> deserialized;
        try (ByteArrayInputStream bais = new ByteArrayInputStream(serialized);
            ObjectInputStream ois = new ObjectInputStream(bais)) {
            @SuppressWarnings("unchecked")
            SerializableDefaultTimeBasedFileNamingAndTriggeringPolicy<Object> tmp = (SerializableDefaultTimeBasedFileNamingAndTriggeringPolicy<Object>) ois.readObject();
            deserialized = tmp;
        }
        // Verify the constant string
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy", deserialized.toString(), "toString() must return the constant identifier after deserialization");
    }

    @Test
    void toStringShouldRemainConstantAfterStart() {
        // Act: invoke the lifecycle method that may initialise internal state
        policy.start();
        // Assert
        assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy", policy.toString(), "toString() must remain unchanged after start()");
    }

    @Test
    void toStringShouldBeThreadSafe() throws InterruptedException, ExecutionException {
        final int threadCount = 10;
        final int callsPerThread = 100;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        List<Callable<String>> tasks = new ArrayList<>();
        for (int i = 0; i < threadCount; i++) {
            tasks.add(() -> {
                String last = null;
                for (int j = 0; j < callsPerThread; j++) {
                    last = policy.toString();
                }
                return last;
            });
        }
        // Submit all tasks and wait for completion
        List<Future<String>> futures = executor.invokeAll(tasks);
        executor.shutdown();
        assertTrue(executor.awaitTermination(5, TimeUnit.SECONDS), "Executor should terminate within timeout");
        // Verify every result matches the expected constant
        for (Future<String> future : futures) {
            String result = future.get();
            assertEquals("c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy", result, "All concurrent toString() calls must return the constant identifier");
        }
    }

    @Override
    public String toString() {
        // This toString belongs to the test class itself; it is not used by the
        // assertions but is kept to preserve the original source structure.
        return "c.q.l.core.rolling.DefaultTimeBasedFileNamingAndTriggeringPolicy";
    }
}
