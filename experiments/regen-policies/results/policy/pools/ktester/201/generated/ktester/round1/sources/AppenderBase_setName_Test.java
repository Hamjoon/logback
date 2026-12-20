package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@ExtendWith(MockitoExtension.class)
class AppenderBase_setName_Test {

    private TestAppender appender;

    /**
     * Minimal concrete implementation of {@link AppenderBase}.
     */
    private static class TestAppender extends AppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op – we only need a concrete class to instantiate.
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new TestAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test (good practice,
        // although the current tests do not start it).
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    @Test
    @DisplayName("setName should store the supplied name")
    void setNameStoresProvidedValue() {
        // given
        String expectedName = "myAppender";
        // when
        appender.setName(expectedName);
        // then
        assertEquals(expectedName, appender.getName(), "Appender name should be the same as the value passed to setName");
    }

    @Test
    @DisplayName("setName should allow null values")
    void setNameAcceptsNull() {
        // given
        String expectedName = null;
        // when
        appender.setName(expectedName);
        // then
        assertNull(appender.getName(), "Appender name should be null after setting a null value");
    }

    @ParameterizedTest(name = "[{index}] setName(''{0}'') → getName() = ''{0}''")
    @CsvSource({ // regular non‑empty name
    "'Appender1'", // empty string
    "''", // whitespace only (three spaces)
    "'   '", // special symbols
    "'!@#$%^&*()_+'", // Unicode + emoji
    "'测试Appender🚀'" })
    @DisplayName("setName should store various string values unchanged")
    void setNameStoresVariousStrings(String name) {
        // when
        appender.setName(name);
        // then
        assertEquals(name, appender.getName(), "Appender name should be stored exactly as supplied");
    }

    @Test
    @DisplayName("setName should store a very long string (5000 'a's) without truncation")
    void setNameStoresVeryLongString() {
        // given
        StringBuilder sb = new StringBuilder(5000);
        for (int i = 0; i < 5000; i++) {
            sb.append('a');
        }
        String longName = sb.toString();
        // when
        appender.setName(longName);
        // then
        assertEquals(5000, appender.getName().length(), "Length of stored name should be 5000");
        assertEquals(longName, appender.getName(), "Stored long name should match the supplied value");
    }

    @Test
    @DisplayName("setName called twice with the same value should simply overwrite")
    void setNameCalledTwiceWithSameValue() {
        // given
        String name = "Appender1";
        // when
        appender.setName(name);
        // second call with identical value
        appender.setName(name);
        // then
        assertEquals(name, appender.getName(), "Getter should still return the same value after duplicate assignment");
    }

    @Test
    @DisplayName("setName after the appender has been started should not affect started flag")
    void setNameAfterStartDoesNotChangeStartedFlag() {
        // given
        // start the appender; started flag becomes true
        appender.start();
        assertTrue(appender.isStarted(), "Pre‑condition: appender must be started");
        // when
        String newName = "StartedAppender";
        appender.setName(newName);
        // then
        assertEquals(newName, appender.getName(), "Name should be updated even after start");
        assertTrue(appender.isStarted(), "Started flag must remain true after setName");
    }

    @Test
    @DisplayName("setName after the appender has been stopped (never started) should keep started flag false")
    void setNameAfterStopKeepsStartedFalse() {
        // pre‑condition: appender is not started
        assertFalse(appender.isStarted(), "Pre‑condition: appender must be not started");
        // when
        String name = "StoppedAppender";
        appender.setName(name);
        // then
        assertEquals(name, appender.getName(), "Name should be stored after stop (even though stop was never called)");
        assertFalse(appender.isStarted(), "Started flag must remain false");
    }

    @Test
    @DisplayName("multiple sequential setName calls should reflect the last assignment")
    void setNameMultipleSequentialAssignments() {
        // when
        appender.setName("FirstName");
        appender.setName("SecondName");
        appender.setName("ThirdName");
        // then
        assertEquals("ThirdName", appender.getName(), "Getter should return the value from the last setName call");
    }

    @Test
    @DisplayName("concurrent setName invocations should result in one of the supplied values")
    void setNameConcurrentUpdates() throws InterruptedException {
        // given
        final String nameA = "ThreadA";
        final String nameB = "ThreadB";
        Thread threadA = new Thread(() -> appender.setName(nameA));
        Thread threadB = new Thread(() -> appender.setName(nameB));
        // when
        threadA.start();
        threadB.start();
        threadA.join();
        threadB.join();
        // then
        String resultingName = appender.getName();
        assertTrue(nameA.equals(resultingName) || nameB.equals(resultingName), "Resulting name should be either '" + nameA + "' or '" + nameB + "'");
    }
}
