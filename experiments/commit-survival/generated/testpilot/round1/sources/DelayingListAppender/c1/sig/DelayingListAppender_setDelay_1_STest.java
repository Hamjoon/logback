package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DelayingListAppender;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.classic.Level;
import org.junit.Test;
import static org.junit.Assert.*;

public class DelayingListAppender_setDelay_1_STest {

    @Test
    public void testSetDelay() {
        // Create the appender and start it (required by AppenderBase)
        DelayingListAppender<LoggingEvent> appender = new DelayingListAppender<>();
        appender.start();

        // Prepare a simple logging event
        LoggingEvent event = new LoggingEvent(
                "ch.qos.logback.core.testUtil.DelayingListAppender_setDelay_1_STest",
                org.slf4j.LoggerFactory.getLogger("test"),
                Level.INFO,
                "test message",
                null,
                null);

        // ---- Test with a non‑zero delay ----
        int delayMs = 200;
        appender.setDelay(delayMs);

        long startNs = System.nanoTime();
        appender.doAppend(event);
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        // The elapsed time should be at least the configured delay (allow a small tolerance)
        assertTrue("Elapsed time (" + elapsedMs + " ms) should be >= delay (" + delayMs + " ms)",
                elapsedMs >= delayMs - 20);

        // ---- Test with zero delay ----
        appender.setDelay(0);

        startNs = System.nanoTime();
        appender.doAppend(event);
        elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        // With zero delay the operation should be essentially instantaneous (tolerance 50 ms)
        assertTrue("Elapsed time with zero delay (" + elapsedMs + " ms)```java
package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DelayingListAppender;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.classic.Level;
import org.junit.Test;
import static org.junit.Assert.*;

public class DelayingListAppender_setDelay_1_STest {

    @Test
    public void testSetDelay() {
        // Create the appender and start it (required by AppenderBase)
        DelayingListAppender<LoggingEvent> appender = new DelayingListAppender<>();
        appender.start();

        // Prepare a simple logging event
        LoggingEvent event = new LoggingEvent(
                "ch.qos.logback.core.testUtil.DelayingListAppender_setDelay_1_STest",
                org.slf4j.LoggerFactory.getLogger("test"),
                Level.INFO,
                "test message",
                null,
                null);

        // ---- Test with a non‑zero delay ----
        int delayMs = 200;
        appender.setDelay(delayMs);

        long startNs = System.nanoTime();
        appender.doAppend(event);
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        // The elapsed time should be at least the configured delay (allow a small tolerance)
        assertTrue("Elapsed time (" + elapsedMs + " ms) should be >= delay (" + delayMs + " ms)",
                elapsedMs >= delayMs - 20);

        // ---- Test with zero delay ----
        appender.setDelay(0);

        startNs = System.nanoTime();
        appender.doAppend(event);
        elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        // With zero delay the operation should be essentially instantaneous (tolerance 50 ms)
        assertTrue("Elapsed time with zero delay (" + elapsedMs + " ms) should be < 50 ms",
               ```java
package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.DelayingListAppender;
import ch.qos.logback.classic.spi.LoggingEvent;
import ch.qos.logback.classic.Level;
import org.junit.Test;
import static org.junit.Assert.*;

public class DelayingListAppender_setDelay_1_STest {

    @Test
    public void testSetDelay() {
        // Create the appender and start it (required by AppenderBase)
        DelayingListAppender<LoggingEvent> appender = new DelayingListAppender<>();
        appender.start();

        // Prepare a simple logging event
        LoggingEvent event = new LoggingEvent(
                "ch.qos.logback.core.testUtil.DelayingListAppender_setDelay_1_STest",
                org.slf4j.LoggerFactory.getLogger("test"),
                Level.INFO,
                "test message",
                null,
                null);

        // ---- Test with a non‑zero delay ----
        int delayMs = 200;
        appender.setDelay(delayMs);

        long startNs = System.nanoTime();
        appender.doAppend(event);
        long elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        // The elapsed time should be at least the configured delay (allow a small tolerance)
        assertTrue("Elapsed time (" + elapsedMs + " ms) should be >= delay (" + delayMs + " ms)",
                elapsedMs >= delayMs - 20);

        // ---- Test with zero delay ----
        appender.setDelay(0);

        startNs = System.nanoTime();
        appender.doAppend(event);
        elapsedMs = (System.nanoTime() - startNs) / 1_000_000L;

        // With zero delay the operation should be essentially instantaneous (tolerance 50 ms)
        assertTrue("Elapsed time with zero delay (" + elapsedMs + " ms) should be < 50 ms",
                elapsedMs < 50);

        // Clean up
        appender.stop();
    }
}
