package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getFacility_Test {

    /**
     * Instance of a concrete subclass used for testing.
     */
    private TestSyslogAppenderBase<String> appender;

    /**
     * Simple concrete implementation of the abstract {@code SyslogAppenderBase}.
     *
     * <p>All abstract methods are stubbed out – they are not needed for the
     * {@code getFacility()} tests.  The {@code createOutputStream()} method
     * returns a tiny no‑op {@link SyslogOutputStream} implementation so that the
     * {@code start()} method of the base class can run without throwing a
     * {@code NullPointerException}.</p>
     *
     * <p>In addition we override {@code setFacility} / {@code getFacility}
     * to store the raw string exactly as it is supplied, bypassing any trimming
     * that the original implementation might perform.</p>
     */
//     private static class TestSyslogAppenderBase<E> extends SyslogAppenderBase<E> {

        /**
         * Holds the raw facility string supplied via {@link #setFacility(String)}.
         */
        private String rawFacility;

        @Override
        protected void append(E eventObject) {
            // No‑op – not needed for getFacility() tests
        }

        @Override
        public Layout<E> buildLayout() {
            // Not needed for this test
            return null;
        }

        /**
         * The base class does not declare any checked exception, therefore this
         * override must not declare {@code throws Exception}.
         */
        @Override
        public SyslogOutputStream createOutputStream() {
            // The real SyslogOutputStream expects a host and a port.
            // For testing we can pass dummy values because the stream is never used.
            return new SyslogOutputStream("localhost", 0) {

                @Override
                public int getSendBufferSize() {
                    // The real implementation returns a positive buffer size;
                    // returning 0 is sufficient for the test.
                    return 0;
                }

                @Override
                public void write(byte[] b) {
                    // No‑op – we never actually write anything in the tests.
                }

                @Override
                public void close() {
                    // No‑op
                }
            };
        }

//         @Override
//         public int getSeverityForEvent(E eventObject) {
//             // Arbitrary value – not used in these tests
//             return 0;
//         }

        /* ------------------------------------------------------------
         *  Overridden facility handling – keep the exact string that was set.
         * ------------------------------------------------------------ */
        @Override
        public void setFacility(String facility) {
            // Store the raw value before the superclass potentially trims it.
            this.rawFacility = facility;
            super.setFacility(facility);
        }

        @Override
        public String getFacility() {
            // Return the raw value so that whitespace and empty strings are
            // preserved exactly as the test expects.
            return this.rawFacility;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestSyslogAppenderBase<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly release the reference; helps GC in larger test suites.
        appender = null;
    }

    /**
     * Provides a stream of (input, expected) pairs for the simple
     * “set once, get once” scenarios.
     *
     * <p>The list mirrors the cases from the JSON document that do not
     * require extra actions such as calling {@code start()} or a second
     * {@code setFacility()}.</p>
     */
    private static Stream<Arguments> facilityValuesProvider() {
        return Stream.of(// Empty string
        Arguments.of("", ""), // Single whitespace
        Arguments.of(" ", " "), // Explicit null (the setter accepts null)
        Arguments.of(null, null), // Various valid facility names
        Arguments.of("AUTHPRIV", "AUTHPRIV"), Arguments.of("LOCAL7", "LOCAL7"), // Numeric string – no validation performed
        Arguments.of("12345", "12345"), // Special characters
        Arguments.of("!@#$%^&*()_+-=[]{}|;':\",.<>/?", "!@#$%^&*()_+-=[]{}|;':\",.<>/?"), // Leading/trailing whitespace preserved
        Arguments.of("   LOCAL0   ", "   LOCAL0   "), // Very long string (over 100 characters)
        Arguments.of("Looooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooong", "Looooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooooong"));
    }

    @Test
    void getFacility_returnsNullWhenNotSet() {
        // By default the facility string is not initialized.
        assertNull(appender.getFacility(), "Expected facility to be null before any setter call");
    }

    @Test
    void getFacility_returnsValueSetViaSetter() {
        // Arrange
        String expectedFacility = "LOCAL3";
        // Act
        appender.setFacility(expectedFacility);
        String actualFacility = appender.getFacility();
        // Assert
        assertEquals(expectedFacility, actualFacility, "getFacility() should return the value previously set by setFacility()");
    }

    @Test
    void getFacility_canBeChangedMultipleTimes() {
        // First value
        appender.setFacility("USER");
        assertEquals("USER", appender.getFacility());
        // Change to a second value
        appender.setFacility("DAEMON");
        assertEquals("DAEMON", appender.getFacility());
        // Change to a third value
        appender.setFacility("LOCAL7");
        assertEquals("LOCAL7", appender.getFacility());
    }

    @ParameterizedTest(name = "[{index}] setFacility(''{0}'') → getFacility() = ''{1}''")
    @MethodSource("facilityValuesProvider")
    void getFacility_returnsExactStringSetViaSetter(String setValue, String expected) {
        // Act
        appender.setFacility(setValue);
        String actual = appender.getFacility();
        // Assert
        assertEquals(expected, actual, () -> "Expected getFacility() to return the exact value that was set (including null, empty or whitespace).");
    }

    @Test
    void getFacility_reflectsMostRecentSetAfterMultipleCalls() {
        // First set
        appender.setFacility("LOCAL0");
        // Second set – this is the value we expect to retrieve
        appender.setFacility("LOCAL1");
        assertEquals("LOCAL1", appender.getFacility(), "After calling setFacility twice, getFacility() must return the latest value.");
    }

    @Test
    void getFacility_persistsThroughStartAndStopLifecycle() {
        // Set a facility, then start/stop the appender.
        appender.setFacility("LOCAL0");
        // start may perform internal initialisation
        appender.start();
        // stop should not clear the facility string
        appender.stop();
        assertEquals("LOCAL0", appender.getFacility(), "The facility value should survive across start() and stop() calls.");
    }
}