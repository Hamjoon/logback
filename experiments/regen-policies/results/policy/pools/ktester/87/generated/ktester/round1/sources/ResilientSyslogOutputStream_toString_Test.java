package ch.qos.logback.core.recovery;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.net.SocketException;
import java.net.UnknownHostException;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

@ExtendWith(MockitoExtension.class)
class ResilientSyslogOutputStream_toString_Test {

    /**
     * Instance under test – created in {@link #setupBeforeEach()}.
     */
    private ResilientSyslogOutputStream resilientSyslogOutputStream;

    @BeforeEach
    void setupBeforeEach() throws UnknownHostException, SocketException {
        /*
         * The constructor of {@link ResilientSyslogOutputStream} creates a
         * {@link SyslogOutputStream} which opens a UDP socket.  Using
         * {@code localhost} with the standard syslog port (514) is safe for a unit
         * test because the socket is created but no data is sent.
         */
        resilientSyslogOutputStream = new ResilientSyslogOutputStream("localhost", 514);
    }

    @Test
    @DisplayName("toString() returns class ResilientSyslogOutputStream_toString_Testwith identity hash code")
    void toString_returnsClassNameAndIdentityHashCode() {
        // when
        String result = resilientSyslogOutputStream.toString();
        // then – the format must be exactly as defined in the source:
        // "c.q.l.c.recovery.ResilientSyslogOutputStream@" + System.identityHashCode(this)
        String expectedPrefix = "c.q.l.c.recovery.ResilientSyslogOutputStream@";
        assertTrue(result.startsWith(expectedPrefix), () -> "Result should start with '" + expectedPrefix + "' but was '" + result + "'");
        // Extract the hash part and compare it with System.identityHashCode(...)
        String hashPart = result.substring(expectedPrefix.length());
        int parsedHash = Integer.parseInt(hashPart);
        int actualHash = System.identityHashCode(resilientSyslogOutputStream);
        assertEquals(actualHash, parsedHash, () -> "Parsed hash (" + parsedHash + ") does not match identityHashCode (" + actualHash + ")");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("toString() returns a non‑null, non‑empty String")
    void toString_isNonNullAndNonEmpty() {
        String result = resilientSyslogOutputStream.toString();
        assertNotNull(result, "toString() must not return null");
        assertFalse(result.isEmpty(), "toString() must not return an empty string");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("toString() is idempotent on the same instance")
    void toString_isIdempotent() {
        String first = resilientSyslogOutputStream.toString();
        String second = resilientSyslogOutputStream.toString();
        assertEquals(first, second, "Multiple calls should return identical strings");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Two distinct instances produce different toString() values")
    void toString_twoInstancesDifferent() throws UnknownHostException, SocketException {
        ResilientSyslogOutputStream other = new ResilientSyslogOutputStream("127.0.0.1", 514);
        String first = resilientSyslogOutputStream.toString();
        String second = other.toString();
        assertNotEquals(first, second, "Different instances must have different identity hash codes in their toString() output");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("toString() starts exactly with the expected prefix")
    void toString_exactPrefix() {
        String result = resilientSyslogOutputStream.toString();
        String expectedPrefix = "c.q.l.c.recovery.ResilientSyslogOutputStream@";
        assertTrue(result.startsWith(expectedPrefix), () -> "Result should start with exact prefix '" + expectedPrefix + "'");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Changing syslogHost and port does not affect toString() output")
    void toString_fieldsDoNotAffectOutput() throws IOException {
        String original = resilientSyslogOutputStream.toString();
        // mutate fields – they are package‑private, thus directly accessible here
        resilientSyslogOutputStream.syslogHost = "someOtherHost";
        resilientSyslogOutputStream.port = 9999;
        String afterMutation = resilientSyslogOutputStream.toString();
        assertEquals(original, afterMutation, "toString() must ignore mutable fields and remain unchanged after mutation");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Concurrent calls to toString() all return the same content")
    void toString_concurrentConsistency() throws InterruptedException, ExecutionException {
        final int THREAD_COUNT = 10;
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_COUNT);
        CountDownLatch readyLatch = new CountDownLatch(THREAD_COUNT);
        CountDownLatch startLatch = new CountDownLatch(1);
        List<Future<String>> futures = new ArrayList<>();
        for (int i = 0; i < THREAD_COUNT; i++) {
            futures.add(executor.submit(() -> {
                // signal readiness
                readyLatch.countDown();
                // wait for the go‑signal
                startLatch.await();
                return resilientSyslogOutputStream.toString();
            }));
        }
        // Wait until all threads are ready
        readyLatch.await();
        // Release them simultaneously
        startLatch.countDown();
        // Collect results
        String expected = resilientSyslogOutputStream.toString();
        for (Future<String> f : futures) {
            assertEquals(expected, f.get(), "All concurrent toString() calls must return the same string content");
        }
        executor.shutdownNow();
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Each toString() call returns a new String object with equal content")
    void toString_distinctStringObjects() {
        String first = resilientSyslogOutputStream.toString();
        String second = resilientSyslogOutputStream.toString();
        // Content must be equal
        assertEquals(first, second, "String contents must be equal");
        // But they should be distinct objects (String is immutable, JIT may intern literals,
        // but toString() creates a new String each call, so reference equality should be false)
        assertNotSame(first, second, "Each call should produce a new String instance");
    }

    /* --------------------------------------------------------------------- */
    @Test
    @DisplayName("Hash part after '@' parses as signed int and equals identityHashCode")
    void toString_hashPartParsesSignedInteger() {
        String result = resilientSyslogOutputStream.toString();
        String prefix = "c.q.l.c.recovery.ResilientSyslogOutputStream@";
        assertTrue(result.startsWith(prefix), "Result must start with the expected prefix");
        String hashPart = result.substring(prefix.length());
        // Parsing must succeed even if the hash is negative
        int parsed = Integer.parseInt(hashPart);
        int actual = System.identityHashCode(resilientSyslogOutputStream);
        assertEquals(actual, parsed, "Parsed hash should equal System.identityHashCode of the instance");
    }
}
