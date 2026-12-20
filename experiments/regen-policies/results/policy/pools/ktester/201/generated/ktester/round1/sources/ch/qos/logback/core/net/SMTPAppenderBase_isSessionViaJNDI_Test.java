package ch.qos.logback.core.net;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import jakarta.mail.Session;
import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.Layout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import ch.qos.logback.core.helpers.CyclicBuffer;
import java.util.Collections;
import java.util.Map;
import ch.qos.logback.core.pattern.Converter;
import java.util.function.Supplier;
import ch.qos.logback.core.pattern.DynamicConverter;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_isSessionViaJNDI_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete implementation used only for testing the getter/setter.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // No‑op for the test – we never invoke this path.
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // Return a dummy layout; its behaviour is irrelevant for this test.
            return new PatternLayoutBase<String>() {

                @Override
                public String doLayout(String event) {
                    return toPattern;
                }

                // In newer Logback versions this method is public.
                @Override
                public Map<String, String> getDefaultConverterMap() {
                    return Collections.emptyMap();
                }

                // New abstract method introduced in recent Logback releases.
                @Override
                public Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
                    return Collections.emptyMap();
                }
            };
        }

//         @Override
//         protected Layout<String> makeSubjectLayout(String subjectStr) {
//             // Return a dummy layout; its behaviour is irrelevant for this test.
//             return new Layout<String>() {
// 
//                 @Override
//                 public String doLayout(String event) {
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
//                 @Override
//                 public String getContentType() {
//                     // Simple plain‑text content type for the test.
//                     return "text/plain";
//                 }
// 
//                 // Layout now requires header/footer methods.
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
        protected void subAppend(CyclicBuffer<String> cb, String eventObject) {
            // No‑op – not needed for the getter test.
        }
        // The abstract methods from AppenderBase that are not relevant for this test
        // are already satisfied by the default implementations in the superclass.
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
        // The appender does not need to be started for testing the getter/setter,
        // but we start/stop it to keep the lifecycle consistent.
        appender.start();
    }

    @AfterEach
    void teardownAfterEach() {
        if (appender != null) {
            appender.stop();
        }
    }

    private static Stream<org.junit.jupiter.params.provider.Arguments> provideRepeatedSetScenarios() {
        return Stream.of(org.junit.jupiter.params.provider.Arguments.of(true, true, true), org.junit.jupiter.params.provider.Arguments.of(false, false, false));
    }

    @Test
    void defaultSessionViaJNDI_isFalse() {
        // GIVEN a freshly created appender (setup in @BeforeEach)
        // WHEN we query the flag
        boolean result = appender.isSessionViaJNDI();
        // THEN it should be false by default
        assertFalse(result, "sessionViaJNDI should be false by default");
    }

    @Test
    void setSessionViaJNDI_trueReturnsTrue() {
        // GIVEN an appender with default state
        // WHEN we set the flag to true
        appender.setSessionViaJNDI(true);
        // THEN the getter must reflect the change
        assertTrue(appender.isSessionViaJNDI(), "sessionViaJNDI should be true after setting it to true");
    }

    @Test
    void setSessionViaJNDI_falseReturnsFalse() {
        // GIVEN an appender where the flag has been set to true
        appender.setSessionViaJNDI(true);
        assertTrue(appender.isSessionViaJNDI(), "pre‑condition failed");
        // WHEN we set the flag back to false
        appender.setSessionViaJNDI(false);
        // THEN the getter must return false
        assertFalse(appender.isSessionViaJNDI(), "sessionViaJNDI should be false after setting it to false");
    }

    @Test
    void repeatedSetSessionViaJNDI_trueIdempotent() {
        // Call setSessionViaJNDI(true) twice – the result must stay true.
        appender.setSessionViaJNDI(true);
        appender.setSessionViaJNDI(true);
        assertTrue(appender.isSessionViaJNDI(), "Calling setSessionViaJNDI(true) repeatedly should keep the flag true");
    }

    @Test
    void repeatedSetSessionViaJNDI_falseIdempotent() {
        // Call setSessionViaJNDI(false) twice – the result must stay false.
        appender.setSessionViaJNDI(false);
        appender.setSessionViaJNDI(false);
        assertFalse(appender.isSessionViaJNDI(), "Calling setSessionViaJNDI(false) repeatedly should keep the flag false");
    }

    @Test
    void flagPersistsThroughStartAndStop() {
        // Set to true, then invoke lifecycle methods.
        appender.setSessionViaJNDI(true);
        // stop the appender
        appender.stop();
        // start it again
        appender.start();
        assertTrue(appender.isSessionViaJNDI(), "sessionViaJNDI should remain true after start/stop cycles");
    }

    @Test
    void flagReflectsLastSetAfterLifecycle() {
        // true → false → start → check that false is retained.
        appender.setSessionViaJNDI(true);
        appender.setSessionViaJNDI(false);
        // lifecycle call should not modify the flag
        appender.start();
        assertFalse(appender.isSessionViaJNDI(), "sessionViaJNDI should be false after being set to false, even after start()");
    }

    @Test
    void unrelatedPropertySetUsernameDoesNotAffectFlag() {
        // Changing username must not toggle sessionViaJNDI.
        appender.setUsername("john.doe");
        assertFalse(appender.isSessionViaJNDI(), "sessionViaJNDI should stay false after setting an unrelated property (username)");
    }

    @Test
    void unrelatedPropertySetPasswordDoesNotAffectFlagWhenFlagIsTrue() {
        // Set flag to true, then change password – flag must stay true.
        appender.setSessionViaJNDI(true);
        appender.setPassword("secret");
        assertTrue(appender.isSessionViaJNDI(), "sessionViaJNDI should stay true after changing an unrelated property (password)");
    }

    @ParameterizedTest
    @MethodSource("provideRepeatedSetScenarios")
    void repeatedSetSessionViaJNDI_idempotent(boolean firstSet, boolean secondSet, boolean expected) {
        appender.setSessionViaJNDI(firstSet);
        appender.setSessionViaJNDI(secondSet);
        assertEquals(expected, appender.isSessionViaJNDI(), "Repeated setSessionViaJNDI calls should result in expected flag value");
    }
}