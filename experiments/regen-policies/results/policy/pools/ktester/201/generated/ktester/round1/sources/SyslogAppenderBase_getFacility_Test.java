package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.nio.charset.Charset;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import ch.qos.logback.core.Layout;

@ExtendWith(MockitoExtension.class)
class SyslogAppenderBase_getFacility_Test {

    /**
     * Mocked collaborators required by the concrete subclass.
     */
    @Mock
    private Layout<String> mockLayout;

    @Mock
    private SyslogOutputStream mockOutputStream;

    /**
     * Instance under test.
     */
    private TestSyslogAppender appender;

    /**
     * Concrete test implementation of the abstract class.
     */
    private static class TestSyslogAppender extends SyslogAppenderBase<String> {

        private final Layout<String> layout;

        private final SyslogOutputStream outputStream;

        TestSyslogAppender(Layout<String> layout, SyslogOutputStream outputStream) {
            this.layout = layout;
            this.outputStream = outputStream;
        }

        @Override
        public Layout<String> buildLayout() {
            return layout;
        }

        @Override
        public SyslogOutputStream createOutputStream() {
            return outputStream;
        }

        @Override
        public int getSeverityForEvent(Object eventObject) {
            // For the purpose of these tests the severity is irrelevant.
            return 0;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh appender instance for each test.
        appender = new TestSyslogAppender(mockLayout, mockOutputStream);
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to avoid side‑effects.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    void getFacility_returnsNullWhenNotSet() {
        // By default the facility string is null.
        Assertions.assertNull(appender.getFacility(), "Expected facility to be null before any setter call");
    }

    @Test
    void getFacility_returnsValuePreviouslySet() {
        // Arrange
        String expectedFacility = "LOCAL3";
        appender.setFacility(expectedFacility);
        // Act
        String actualFacility = appender.getFacility();
        // Assert
        Assertions.assertEquals(expectedFacility, actualFacility, "Getter should return the value previously supplied to the setter");
    }

    @Test
    void getFacility_allowsChangingValue() {
        // First value
        String first = "USER";
        appender.setFacility(first);
        Assertions.assertEquals(first, appender.getFacility());
        // Change to a second value
        String second = "DAEMON";
        appender.setFacility(second);
        Assertions.assertEquals(second, appender.getFacility(), "Getter should reflect the most recent value set via the setter");
    }

    @Test
    void getFacility_isIndependentOfOtherProperties() {
        // Set a variety of other properties; they must not affect facility.
        appender.setSyslogHost("localhost");
        appender.setPort(514);
        appender.setMaxMessageSize(1024);
        appender.setCharset(Charset.forName("UTF-8"));
        appender.setSuffixPattern("%msg");
        // Facility remains null until explicitly set.
        Assertions.assertNull(appender.getFacility(), "Facility should stay null when unrelated properties are changed");
        // Now set facility and verify it is still returned correctly.
        String facility = "AUTH";
        appender.setFacility(facility);
        Assertions.assertEquals(facility, appender.getFacility(), "Getter should still return the value set via setFacility");
    }

    @Test
    void getFacility_returnsEmptyStringWhenSetEmpty() {
        // Empty string is a legitimate value – it must be stored verbatim.
        appender.setFacility("");
        Assertions.assertEquals("", appender.getFacility(), "Getter should return an empty string after setFacility(\"\")");
    }

    @Test
    void getFacility_returnsNullWhenSetNull() {
        // Explicitly setting null should reset the internal field to null.
        appender.setFacility(null);
        Assertions.assertNull(appender.getFacility(), "Getter should return null after setFacility(null)");
    }

    @Test
    void getFacility_remainsAfterChangingOtherProperties() {
        // Set facility first.
        String facility = "AUTH";
        appender.setFacility(facility);
        // Change unrelated properties afterwards.
        appender.setSyslogHost("example.com");
        appender.setPort(1514);
        appender.setCharset(Charset.forName("UTF-16"));
        appender.setSuffixPattern("%msg%n");
        appender.setMaxMessageSize(2048);
        // Facility must stay unchanged.
        Assertions.assertEquals(facility, appender.getFacility(), "Facility value must survive modifications of other settings");
    }

    @ParameterizedTest(name = "setFacility({0}) → getFacility() returns same value")
    @ValueSource(strings = { "LOCAL0", "LOCAL3", "KERN" })
    void getFacility_returnsExactStringAfterSet(String facility) {
        appender.setFacility(facility);
        Assertions.assertEquals(facility, appender.getFacility(), "Getter should return the exact string that was set");
    }
}