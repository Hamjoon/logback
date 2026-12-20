package ch.qos.logback.core.net;

import ch.qos.logback.core.boolex.EventEvaluator;
import ch.qos.logback.core.pattern.PatternLayoutBase;
import ch.qos.logback.core.sift.DefaultDiscriminator;
import ch.qos.logback.core.sift.Discriminator;
import ch.qos.logback.core.util.ContentTypeUtil;
import jakarta.mail.Session;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.jupiter.params.provider.Arguments;
import ch.qos.logback.core.boolex.EvaluationException;
import ch.qos.logback.core.Layout;
import java.util.Map;
import java.util.Collections;
import ch.qos.logback.core.pattern.Converter;
import java.util.function.Supplier;
import ch.qos.logback.core.pattern.DynamicConverter;
import ch.qos.logback.core.spi.ContextAwareBase;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setEvaluator_Test {

    private TestSMTPAppender appender;

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase}.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        /**
         * Expose the protected field for verification.
         */
        EventEvaluator<String> getEventEvaluator() {
            return this.eventEvaluator;
        }

        @Override
        protected boolean eventMarksEndOfLife(String eventObject) {
            return false;
        }

        @Override
        protected void fillBuffer(CyclicBuffer<String> cb, StringBuffer sbuf) {
            // no‑op for test
        }

        @Override
        protected PatternLayoutBase<String> makeNewToPatternLayout(String toPattern) {
            // return a dummy layout – not used in these tests
            return new PatternLayoutBase<String>() {

                @Override
                public String doLayout(String event) {
                    return event;
                }

                /**
                 * In newer Logback versions this method must be overridden.
                 */
                @Override
                public Map<String, Supplier<DynamicConverter>> getDefaultConverterSupplierMap() {
                    return Collections.emptyMap();
                }

                /**
                 * The original method is {@code public} in the base class, therefore
                 * we keep the same visibility.
                 */
                @Override
                public Map<String, String> getDefaultConverterMap() {
                    return Collections.emptyMap();
                }
            };
        }

//         @Override
//         protected Layout<String> makeSubjectLayout(String subjectStr) {
//             // return a dummy layout – not used in these tests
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
//                     return "text/plain";
//                 }
// 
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
//                 // New methods introduced in recent Logback versions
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
            // no‑op for test
        }
    }

    /**
     * Simple {@link EventEvaluator} implementation used for deterministic
     * testing. It returns a fixed boolean value supplied via the constructor.
     */
    private static class DummyEvaluator extends ContextAwareBase implements EventEvaluator<String> {

        private final boolean result;

        DummyEvaluator(boolean result) {
            this.result = result;
        }

        @Override
        public boolean evaluate(String event) throws EvaluationException {
            return result;
        }

        @Override
        public void start() {
        }

        @Override
        public void stop() {
        }

        @Override
        public boolean isStarted() {
            return true;
        }

        @Override
        public void setName(String name) {
            // No name handling needed for the test
        }

        @Override
        public String getName() {
            return null;
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestSMTPAppender();
        // The base class expects a Layout; provide a simple one to avoid NPEs.
//         appender.setLayout(new Layout<String>() {

            @Override
            public String doLayout(String event) {
                return event;
            }

            @Override
            public void start() {
            }

            @Override
            public void stop() {
            }

            @Override
            public boolean isStarted() {
                return true;
            }

            @Override
            public String getContentType() {
                return "text/plain";
            }

            @Override
            public String getFileHeader() {
                return null;
            }

            @Override
            public String getFileFooter() {
                return null;
            }

            // New methods required by Layout in recent versions
            @Override
            public String getPresentationHeader() {
                return null;
            }

            @Override
            public String getPresentationFooter() {
                return null;
            }
        });
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped after each test to release any resources.
        if (appender != null) {
            appender.stop();
        }
    }

    /**
     * Supplies the arguments for {@link #setEvaluator_variousScenarios(String, EventEvaluator, EventEvaluator, EventEvaluator)}.
     */
    private static Stream<Arguments> provideSetEvaluatorScenarios() {
        DummyEvaluator evalTrue = new DummyEvaluator(true);
        DummyEvaluator evalFalse = new DummyEvaluator(false);
        return Stream.of(// 1. Assign a non‑null evaluator and verify it is stored.
        Arguments.of("Assign non‑null DummyEvaluator(true)", evalTrue, null, evalTrue), // 2. Assign null and verify the field becomes null.
        Arguments.of("Assign null evaluator", null, null, null), // 3. Assign two different evaluators; the second should overwrite the first.
        Arguments.of("Assign DummyEvaluator(true) then DummyEvaluator(false)", evalTrue, evalFalse, evalFalse));
    }

    @Test
    void setEvaluator_assignsProvidedEvaluator(@Mock EventEvaluator<String> mockEvaluator) {
        // When
        appender.setEvaluator(mockEvaluator);
        // Then
        assertSame(mockEvaluator, appender.getEventEvaluator(), "The evaluator set via setEvaluator should be stored in the appender");
    }

    @Test
    void setEvaluator_allowsNullEvaluator() {
        // When
        appender.setEvaluator(null);
        // Then
        assertNull(appender.getEventEvaluator(), "Setting a null evaluator should result in a null stored reference");
    }

    /**
     * Parameterized test that covers the three scenarios described in the JSON
     * test specification:
     * <ul>
     *   <li>assign a non‑null DummyEvaluator and verify storage</li>
     *   <li>assign null and verify the field becomes null</li>
     *   <li>assign two evaluators sequentially and verify the second overwrites the first</li>
     * </ul>
     */
    @ParameterizedTest(name = "{index}: {0}")
    @MethodSource("provideSetEvaluatorScenarios")
    void setEvaluator_variousScenarios(String description, EventEvaluator<String> firstEvaluator, EventEvaluator<String> secondEvaluator, EventEvaluator<String> expectedEvaluator) {
        // First assignment (if any)
        appender.setEvaluator(firstEvaluator);
        // Second assignment (if any)
        if (secondEvaluator != null) {
            appender.setEvaluator(secondEvaluator);
        }
        // Verify that the internal field matches the expected final evaluator
        assertSame(expectedEvaluator, appender.getEventEvaluator(), "After the scenario '" + description + "', the stored evaluator should match the expected instance");
    }
}