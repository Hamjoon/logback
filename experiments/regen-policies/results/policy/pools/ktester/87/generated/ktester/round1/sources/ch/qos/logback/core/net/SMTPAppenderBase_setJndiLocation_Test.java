package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.util.List;
import java.util.concurrent.*;
import java.util.stream.Stream;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import java.util.Map;
import java.util.Collections;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setJndiLocation_Test {

    /**
     * Instance of a concrete subclass used for testing.
     */
    private TestSMTPAppenderBase<Object> appender;

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} that satisfies
     * the abstract contract without pulling in any external resources.
     *
     * @param <E> the type of logging event (Object is sufficient for the test)
     */
    private static class TestSMTPAppenderBase<E> extends SMTPAppenderBase<E> {

        @Override
        protected boolean eventMarksEndOfLife(E eventObject) {
            // No‑op for testing; simply return false.
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<E> cb, StringBuffer sbuf) {
            // No‑op for testing.
        }

        @Override
        protected PatternLayoutBase<E> makeNewToPatternLayout(String toPattern) {
            // Return a dummy layout; the concrete behaviour is irrelevant for this test.
            return new PatternLayoutBase<E>() {

                @Override
                public String doLayout(E event) {
                    return toPattern;
                }

                // PatternLayoutBase requires this abstract method.
                @Override
                public Map<String, String> getDefaultConverterMap() {
                    return Collections.emptyMap();
                }
            };
        }

//         @Override
//         protected Layout<E> makeSubjectLayout(String subjectStr) {
//             // Return a dummy layout; the concrete behaviour is irrelevant for this test.
//             return new Layout<E>() {
// 
//                 @Override
//                 public String doLayout(E event) {
//                     return subjectStr;
//                 }
// 
//                 @Override
//                 public void start() {
//                 }
// 
//                 @Override
//                 public void stop() {
//                 }
// 
//                 @Override
//                 public boolean isStarted() {
//                     return true;
//                 }
// 
//                 // Layout requires this abstract method.
//                 @Override
//                 public String getContentType() {
//                     return "text/plain";
//                 }
// 
//                 // Additional abstract methods introduced in newer Logback versions.
//                 @Override
//                 public String getFileHeader() {
//                     return null;
//                 }
// 
//                 @Override
//                 public String getFileFooter() {
//                     return null;
//                 }
// 
//                 @Override
//                 public String getPresentationHeader() {
//                     return null;
//                 }
// 
//                 @Override
//                 public String getPresentationFooter() {
//                     return null;
//                 }
//             };
//         }

        @Override
        protected void subAppend(CyclicBuffer<E> cb, E eventObject) {
            // No‑op; we are not testing sending logic.
        }

        // Override start/stop only to avoid any heavy initialisation that the
        // real implementation might perform (e.g., JNDI look‑ups). The super
        // implementation of AppenderBase.start() simply flips the started flag,
        // which is sufficient for our lifecycle test.
        @Override
        public void start() {
            super.start();
        }

        @Override
        public synchronized void stop() {
            super.stop();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender before each test to avoid state leakage.
        appender = new TestSMTPAppenderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to clean up any
        // background threads that might have been started by the base class.
        if (appender != null) {
            appender.stop();
        }
    }

    private static Stream<Arguments> provideSimpleJndiValues() {
        return Stream.of(Arguments.of("java:/comp/env/mail/Session", "java:/comp/env/mail/Session"), Arguments.of("", ""), Arguments.of(null, null), Arguments.of("   \t  \n  ", "   \t  \n  "));
    }

    @Test
    void setJndiLocation_shouldStoreProvidedValue() {
        // GIVEN
        String expectedLocation = "java:comp/env/mail/Session";
        // WHEN
        appender.setJndiLocation(expectedLocation);
        // THEN
        assertEquals(expectedLocation, appender.getJndiLocation(), "The JNDI location set via setJndiLocation should be returned unchanged by getJndiLocation");
    }

    @ParameterizedTest(name = "{index} => value=''{0}'', expected=''{1}''")
    @MethodSource("provideSimpleJndiValues")
    void setJndiLocation_simpleValues(String input, String expected) {
        // WHEN
        appender.setJndiLocation(input);
        // THEN
        assertEquals(expected, appender.getJndiLocation(), "Getter should return exactly the value passed to the setter");
    }

    @Test
    void setJndiLocation_overwriteExistingValue() {
        // first assignment
        appender.setJndiLocation("first/location");
        assertEquals("first/location", appender.getJndiLocation(), "First value should be stored");
        // second assignment – should replace the first one
        appender.setJndiLocation("second/location");
        assertEquals("second/location", appender.getJndiLocation(), "Second value should overwrite the first one");
    }

    @Test
    void setJndiLocation_doesNotAffectOtherProperties() {
        // set an unrelated property first
        appender.setUsername("user123");
        // set JNDI location
        appender.setJndiLocation("jndi/value");
        // verify both values are stored independently
        assertEquals("jndi/value", appender.getJndiLocation(), "JNDI location should be stored correctly");
        assertEquals("user123", appender.getUsername(), "Username should remain unchanged after setting JNDI location");
    }

    @Test
    void setJndiLocation_acceptsSpecialCharacters() {
        String special = "java:/comp/env/mail/Session?type=SMTP&secure=true";
        appender.setJndiLocation(special);
        assertEquals(special, appender.getJndiLocation(), "Special characters should be preserved");
    }

    @Test
    void setJndiLocation_veryLongStringIsStoredUnchanged() {
        // build a string of length 12 000 (well above 10 KB)
        StringBuilder sb = new StringBuilder(12000);
        sb.append("java:/comp/env/mail/Session/");
        while (sb.length() < 12000) {
            sb.append("x");
        }
        String longString = sb.toString();
        appender.setJndiLocation(longString);
        assertEquals(longString, appender.getJndiLocation(), "The long JNDI location should be stored without truncation");
    }

    @Test
    void setJndiLocation_multipleIdenticalAssignments() {
        String value = "java:/comp/env/mail/Session";
        for (int i = 0; i < 3; i++) {
            appender.setJndiLocation(value);
            assertEquals(value, appender.getJndiLocation(), "After assignment #" + (i + 1) + " the stored value must stay the same");
        }
    }

    @Test
    void setJndiLocation_beforeAndAfterLifecycle() {
        // start the appender – this should not interfere with the JNDI field
        appender.start();
        appender.setJndiLocation("java:/comp/env/mail/Session");
        assertEquals("java:/comp/env/mail/Session", appender.getJndiLocation(), "Value set while started must be stored");
        // stop the appender and set a new value
        appender.stop();
        appender.setJndiLocation("java:/comp/env/mail/SessionAfterStop");
        assertEquals("java:/comp/env/mail/SessionAfterStop", appender.getJndiLocation(), "Value set after stop must be stored");
    }

    @Test
    void setJndiLocation_concurrentAssignmentsDoNotCrash() throws Exception {
        int threadCount = 5;
        List<String> values = List.of("java:/comp/env/mail/Session1", "java:/comp/env/mail/Session2", "java:/comp/env/mail/Session3", "java:/comp/env/mail/Session4", "java:/comp/env/mail/Session5");
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch startLatch = new CountDownLatch(1);
        CountDownLatch doneLatch = new CountDownLatch(threadCount);
        for (int i = 0; i < threadCount; i++) {
            final String val = values.get(i);
            executor.submit(() -> {
                try {
                    // wait for the go‑signal
                    startLatch.await();
                    // perform the assignment
                    appender.setJndiLocation(val);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                } finally {
                    doneLatch.countDown();
                }
            });
        }
        // release all threads at once
        startLatch.countDown();
        // wait for all to finish (with a reasonable timeout)
        assertTrue(doneLatch.await(5, TimeUnit.SECONDS), "Threads should finish quickly");
        // The setter is not synchronized, therefore any of the supplied values
        // is a valid final state. We only assert that no exception was thrown
        // and that the final value is one of the expected ones.
        String finalValue = appender.getJndiLocation();
        assertTrue(values.contains(finalValue), "Final JNDI location should be one of the values set concurrently");
        executor.shutdownNow();
    }
}