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
import static org.mockito.Mockito.*;
import ch.qos.logback.core.boolex.EvaluationException;
import java.util.concurrent.*;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.helpers.CyclicBuffer;
import java.util.Collections;
import java.util.Map;
import ch.qos.logback.core.Context;
// added import
import ch.qos.logback.core.status.Status;

@ExtendWith(MockitoExtension.class)
class SMTPAppenderBase_setEvaluator_Test {

    private TestSMTPAppender appender;

    /**
     * Concrete implementation of the abstract SMTPAppenderBase used only for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<String> {

        // expose the protected field via a public getter for verification
        public EventEvaluator<String> getEventEvaluator() {
            return this.eventEvaluator;
        }

        // Minimal stub implementations required by the abstract class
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
            // return a dummy layout – not used in this test
            return new PatternLayoutBase<String>() {

                @Override
                public String doLayout(String event) {
                    return toPattern;
                }

                // PatternLayoutBase requires this abstract method
                @Override
                public Map<String, String> getDefaultConverterMap() {
                    return Collections.emptyMap();
                }

                // Layout methods that must be implemented
                @Override
                public String getFileHeader() {
                    return null;
                }

                @Override
                public String getFileFooter() {
                    return null;
                }

                @Override
                public String getPresentationHeader() {
                    return null;
                }

                @Override
                public String getPresentationFooter() {
                    return null;
                }
            };
        }

//         @Override
//         protected Layout<String> makeSubjectLayout(String subjectStr) {
//             // return a dummy layout – not used in this test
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
//                 public void setContext(Context context) {
//                 }
// 
//                 @Override
//                 public Context getContext() {
//                     return null;
//                 }
// 
//                 @Override
//                 public void addError(String msg) {
//                 }
// 
//                 @Override
//                 public void addError(String msg, Throwable ex) {
//                 }
// 
//                 @Override
//                 public void addInfo(String msg) {
//                 }
// 
//                 @Override
//                 public void addInfo(String msg, Throwable ex) {
//                 }
// 
//                 @Override
//                 public void addWarn(String msg) {
//                 }
// 
//                 @Override
//                 public void addWarn(String msg, Throwable ex) {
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
     * Simple concrete {@link EventEvaluator} used in a few tests.
     */
    private static class SimpleEventEvaluator implements EventEvaluator<String> {

        private String name;

        private Context context;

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
        public boolean evaluate(String event) throws EvaluationException {
            return true;
        }

        // EventEvaluator also defines setName
        @Override
        public void setName(String name) {
            this.name = name;
        }

        // (optional) getter for completeness
        @Override
        public String getName() {
            return name;
        }

        // ----- ContextAware methods required by EventEvaluator -----
        @Override
        public void setContext(Context context) {
            this.context = context;
        }

        @Override
        public Context getContext() {
            return this.context;
        }

        @Override
        public void addError(String msg) {
        }

        @Override
        public void addError(String msg, Throwable ex) {
        }

        @Override
        public void addInfo(String msg) {
        }

        @Override
        public void addInfo(String msg, Throwable ex) {
        }

        @Override
        public void addWarn(String msg) {
        }

        @Override
        public void addWarn(String msg, Throwable ex) {
        }

        // ContextAware also requires addStatus
        @Override
        public void addStatus(Status status) {
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test
        appender = new TestSMTPAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the appender is stopped to release any resources it might have allocated
        if (appender != null) {
            appender.stop();
        }
    }

    @Test
    void setEvaluator_assignsEvaluatorCorrectly(@Mock EventEvaluator<String> mockEvaluator) {
        // GIVEN – a mock EventEvaluator (provided by Mockito)
        // WHEN – the evaluator is set on the appender
        appender.setEvaluator(mockEvaluator);
        // THEN – the internal field should reference the same instance
        assertSame(mockEvaluator, appender.getEventEvaluator(), "SMTPAppenderBase should store the supplied EventEvaluator instance");
    }

    /* --------------------------------------------------------------
     *  2. Null evaluator handling
     * -------------------------------------------------------------- */
    @Test
    void setEvaluator_acceptsNullWithoutException() {
        // GIVEN – the appender currently has no evaluator (null)
        // WHEN – we explicitly set null
        appender.setEvaluator(null);
        // THEN – the internal field should be null and no exception is thrown
        assertNull(appender.getEventEvaluator(), "Setting a null EventEvaluator should result in a null internal field");
    }

    /* --------------------------------------------------------------
     *  3. Multiple successive calls replace the previous evaluator
     * -------------------------------------------------------------- */
    @Test
    void setEvaluator_multipleCallsReplacePrevious(@Mock EventEvaluator<String> first, @Mock EventEvaluator<String> second) {
        // First assignment
        appender.setEvaluator(first);
        assertSame(first, appender.getEventEvaluator(), "First call should store the first evaluator");
        // Second assignment
        appender.setEvaluator(second);
        assertSame(second, appender.getEventEvaluator(), "Second call should replace the previously stored evaluator");
    }

    /* --------------------------------------------------------------
     *  4. Setting evaluator after the appender has been started
     * -------------------------------------------------------------- */
//     @Test
//     void setEvaluator_afterStart_updatesEvaluator(@Mock EventEvaluator<String> beforeStart, @Mock EventEvaluator<String> afterStart) {
//         // Provide a minimal layout so that start() does not fail due to missing configuration
//         appender.setLayout(new Layout<String>() {
// 
//             @Override
//             public String doLayout(String event) {
//                 return event;
//             }
// 
//             @Override
//             public void start() {
//             }
// 
//             @Override
//             public void stop() {
//             }
// 
//             @Override
//             public boolean isStarted() {
//                 return true;
//             }
// 
//             @Override
//             public void setContext(Context context) {
//             }
// 
//             @Override
//             public Context getContext() {
//                 return null;
//             }
// 
//             @Override
//             public void addError(String msg) {
//             }
// 
//             @Override
//             public void addError(String msg, Throwable ex) {
//             }
// 
//             @Override
//             public void addInfo(String msg) {
//             }
// 
//             @Override
//             public void addInfo(String msg, Throwable ex) {
//             }
// 
//             @Override
//             public void addWarn(String msg) {
//             }
// 
//             @Override
//             public void addWarn(String msg, Throwable ex) {
//             }
// 
//             @Override
//             public String getContentType() {
//                 return "text/plain";
//             }
// 
//             @Override
//             public String getFileHeader() {
//                 return null;
//             }
// 
//             @Override
//             public String getFileFooter() {
//                 return null;
//             }
// 
//             @Override
//             public String getPresentationHeader() {
//                 return null;
//             }
// 
//             @Override
//             public String getPresentationFooter() {
//                 return null;
//             }
//         });
//         // Set an evaluator before start – just to have a known state
//         appender.setEvaluator(beforeStart);
//         assertSame(beforeStart, appender.getEventEvaluator(), "Pre‑start evaluator should be stored");
//         // START the appender (should not throw)
//         appender.start();
//         // AFTER start, set a new evaluator
//         appender.setEvaluator(afterStart);
//         // Verify that the field now points to the new evaluator
//         assertSame(afterStart, appender.getEventEvaluator(), "Evaluator set after start should replace the previous one");
//     }

    /* --------------------------------------------------------------
     *  5. Accepting a concrete EventEvaluator implementation
     * -------------------------------------------------------------- */
    @Test
    void setEvaluator_acceptsConcreteImplementation() {
        // GIVEN – a concrete, non‑mock evaluator
        SimpleEventEvaluator concreteEvaluator = new SimpleEventEvaluator();
        // WHEN – we set it on the appender
        appender.setEvaluator(concreteEvaluator);
        // THEN – the internal reference should be exactly the instance we supplied
        assertSame(concreteEvaluator, appender.getEventEvaluator(), "A concrete EventEvaluator implementation should be accepted");
    }

    /* --------------------------------------------------------------
     *  6. Thread‑safety: concurrent invocations
     * -------------------------------------------------------------- */
    @Test
    void setEvaluator_threadSafety_concurrentCalls() throws Exception {
        // GIVEN – two distinct mock evaluators
        EventEvaluator<String> evaluator1 = mock(EventEvaluator.class);
        EventEvaluator<String> evaluator2 = mock(EventEvaluator.class);
        // Use a barrier so both threads attempt to call setEvaluator at the same time
        CyclicBarrier barrier = new CyclicBarrier(2);
        ExecutorService executor = Executors.newFixedThreadPool(2);
        Callable<Void> task1 = () -> {
            barrier.await();
            appender.setEvaluator(evaluator1);
            return null;
        };
        Callable<Void> task2 = () -> {
            barrier.await();
            appender.setEvaluator(evaluator2);
            return null;
        };
        // WHEN – both tasks are executed concurrently
        Future<Void> f1 = executor.submit(task1);
        Future<Void> f2 = executor.submit(task2);
        // re‑throw any exception
        f1.get();
        f2.get();
        executor.shutdownNow();
        // THEN – no exception was thrown and the final evaluator is one of the two
        EventEvaluator<String> finalEval = appender.getEventEvaluator();
        assertTrue(finalEval == evaluator1 || finalEval == evaluator2, "After concurrent setEvaluator calls the internal field should be one of the supplied evaluators");
    }
}