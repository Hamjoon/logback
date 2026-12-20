package ch.qos.logback.core;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;
import java.io.File;
import java.nio.file.Files;
import java.util.stream.Stream;

class FileAppender_setAppend_Test {

    private FileAppender<Object> appender;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        appender = new FileAppender<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped if it was started during a test.
        if (appender != null && appender.isStarted()) {
            appender.stop();
        }
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> behaviorProvider() {
        return Stream.of(// default – no call to setAppend
        Arguments.of("default", null, true, "isAppend() returns true (default value)"), // single false
        Arguments.of("singleFalse", false, false, "isAppend() returns false after setAppend(false)"), // single true (explicit)
        Arguments.of("singleTrue", true, true, "isAppend() returns true after setAppend(true)"), // false then true
        Arguments.of("falseThenTrue", new boolean[] { false, true }, true, "isAppend() returns true after sequential calls setAppend(false) then setAppend(true)"));
    }

    // -----------------------------------------------------------------
    private static Stream<Arguments> additionalProvider() {
        return Stream.of(// true then false
        Arguments.of("trueThenFalse", new boolean[] { true, false }, false, "isAppend() returns false after setAppend(true) then setAppend(false)"), // false then false (idempotent)
        Arguments.of("falseThenFalse", new boolean[] { false, false }, false, "isAppend() returns false after two consecutive setAppend(false) calls"), // true then true (idempotent)
        Arguments.of("trueThenTrue", new boolean[] { true, true }, true, "isAppend() returns true after two consecutive setAppend(true) calls"), // setAppend after start()
        Arguments.of("afterStart", new Object[] { false, true }, false, "isAppend() returns false after setAppend(false) called post‑start"), // set file then setAppend
        Arguments.of("fileThenAppend", new Object[] { "logs/app.log", false }, false, "getFile() returns \"logs/app.log\" and isAppend() returns false"));
    }

    @Test
    @DisplayName("Default append flag should be true")
    void defaultAppendIsTrue() {
        // By specification the default value of the append flag is true.
        assertTrue(appender.isAppend(), "FileAppender should be in append mode by default");
    }

    @Test
    @DisplayName("setAppend(false) should disable appending")
    void setAppendFalseDisablesAppending() {
        // When we explicitly disable appending, the getter must reflect it.
        appender.setAppend(false);
        assertFalse(appender.isAppend(), "FileAppender should report append=false after setAppend(false)");
    }

    @Test
    @DisplayName("setAppend(true) should enable appending")
    void setAppendTrueEnablesAppending() {
        // First change the flag to false to ensure the method really toggles it.
        appender.setAppend(false);
        assertFalse(appender.isAppend(), "Pre‑condition failed: append flag should be false before re‑enabling");
        // Now re‑enable appending.
        appender.setAppend(true);
        assertTrue(appender.isAppend(), "FileAppender should report append=true after setAppend(true)");
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("behaviorProvider")
    @DisplayName("FileAppender#setAppend behavior matrix")
    void testSetAppendBehavior(String caseId, Object input, boolean expected, String description) {
        // The 'input' can be:
        //   - null   : no call to setAppend (default case)
        //   - Boolean: a single call
        //   - boolean[]: a sequence of calls
        if (input == null) {
            // No invocation – keep default.
        } else if (input instanceof Boolean) {
            appender.setAppend((Boolean) input);
        } else if (input instanceof boolean[]) {
            for (boolean v : (boolean[]) input) {
                appender.setAppend(v);
            }
        } else {
            fail("Unsupported input type for case " + caseId);
        }
        assertEquals(expected, appender.isAppend(), "Case '" + caseId + "': expected isAppend() to be " + expected);
    }

    @ParameterizedTest(name = "[{index}] {3}")
    @MethodSource("additionalProvider")
    @DisplayName("FileAppender#setAppend additional scenarios")
    void testSetAppendAdditionalScenarios(String caseId, Object input, boolean expectedAppend, String description) throws Exception {
        // Helper to create a temporary file for tests that need a real file.
        File tempFile = null;
        try {
            if ("afterStart".equals(caseId)) {
                // 1. create temporary file, set it, start the appender
                tempFile = Files.createTempFile("fa_test_", ".log").toFile();
                appender.setFile(tempFile.getAbsolutePath());
                // Provide a minimal Context to avoid NullPointerExceptions inside start()
                appender.setContext(new ch.qos.logback.core.ContextBase());
                // this will open the file
                appender.start();
                assertTrue(appender.isStarted(), "Appender should be started");
                // 2. now apply the setAppend call (input[0] is the boolean)
                boolean flag = (Boolean) ((Object[]) input)[0];
                appender.setAppend(flag);
                // No further action – we only verify the flag value.
            } else if ("fileThenAppend".equals(caseId)) {
                // input[0] = file name, input[1] = append flag
                Object[] arr = (Object[]) input;
                String fileName = (String) arr[0];
                boolean flag = (Boolean) arr[1];
                appender.setFile(fileName);
                appender.setAppend(flag);
                // Verify that setFile does not get overwritten.
                assertEquals(fileName, appender.getFile(), "File name must stay unchanged after setAppend");
            } else {
                // All other cases are simple sequential calls.
                boolean[] calls = (boolean[]) input;
                for (boolean v : calls) {
                    appender.setAppend(v);
                }
            }
            // Finally, assert the expected append flag.
            assertEquals(expectedAppend, appender.isAppend(), "Case '" + caseId + "': expected isAppend() to be " + expectedAppend);
        } finally {
            // Cleanup the temporary file if it was created.
            if (tempFile != null && tempFile.exists()) {
                // Stop the appender first to release the file handle.
                if (appender.isStarted()) {
                    appender.stop();
                }
                assertTrue(tempFile.delete(), "Temporary log file should be deleted");
            }
        }
    }
}
