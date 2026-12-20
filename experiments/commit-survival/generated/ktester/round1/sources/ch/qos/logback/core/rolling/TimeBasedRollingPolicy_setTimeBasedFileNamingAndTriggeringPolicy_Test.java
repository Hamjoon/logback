package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ch.qos.logback.core.util.FileSize;
import org.mockito.Mockito;
import java.io.File;

@ExtendWith(MockitoExtension.class)
class TimeBasedRollingPolicy_setTimeBasedFileNamingAndTriggeringPolicy_Test {

    private TimeBasedRollingPolicy<Object> rollingPolicy;

    @Mock
    private TimeBasedFileNamingAndTriggeringPolicy<Object> mockTriggeringPolicy;

    /**
     * Minimal concrete implementation – enough for the compiler.
     */
//     static class DummyTimeBasedFileNamingAndTriggeringPolicy<E> implements TimeBasedFileNamingAndTriggeringPolicy<E> {

        @Override
        public boolean isTriggeringEvent(File activeFile, E event) {
            return false;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return "dummy";
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public void setCurrentTime(long now) {
            // no‑op – not needed for these tests
        }

        @Override
        public long getCurrentTime() {
            // simple implementation sufficient for the tests
            return System.currentTimeMillis();
        }
    }

    /**
     * Another concrete subclass used to verify that any subclass is accepted.
     */
//     static class CustomTimeBasedFileNamingAndTriggeringPolicy<E> implements TimeBasedFileNamingAndTriggeringPolicy<E> {

        @Override
        public boolean isTriggeringEvent(File activeFile, E event) {
            return false;
        }

        @Override
        public String getCurrentPeriodsFileNameWithoutCompressionSuffix() {
            return "custom";
        }

        @Override
        public void start() {
            // no‑op
        }

        @Override
        public void stop() {
            // no‑op
        }

        @Override
        public void setCurrentTime(long now) {
            // no‑op – not needed for these tests
        }

        @Override
        public long getCurrentTime() {
            // simple implementation sufficient for the tests
            return System.currentTimeMillis();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage.
        rollingPolicy = new TimeBasedRollingPolicy<>();
    }

    @AfterEach
    void teardownAfterEach() {
        // Ensure the policy is stopped after each test to release any background resources
        // (e.g., compression or cleanup futures) that might have been started in other tests.
        if (rollingPolicy != null) {
            rollingPolicy.stop();
        }
    }

    @Test
    void setTimeBasedFileNamingAndTriggeringPolicy_assignsPolicy() {
        // GIVEN: a fresh TimeBasedRollingPolicy and a mocked TimeBasedFileNamingAndTriggeringPolicy
        assertNull(rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "Initially the triggering policy should be null.");
        // WHEN: the setter is invoked
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggeringPolicy);
        // THEN: the getter should return the same instance that was set
        assertSame(mockTriggeringPolicy, rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "The triggering policy returned by the getter must be the same instance set via the setter.");
    }

    @Test
    void setTimeBasedFileNamingAndTriggeringPolicy_allowsNull() {
        // GIVEN: a policy already set to a non‑null value
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggeringPolicy);
        assertNotNull(rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "Pre‑condition: the triggering policy should be non‑null before setting null.");
        // WHEN: the setter is called with null
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(null);
        // THEN: the getter should now return null
        assertNull(rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "Setting a null triggering policy should result in a null value from the getter.");
    }

    @Test
    @DisplayName("basic functionality – non‑null policy is stored, other fields unchanged")
    void basicFunctionality_nonNullPolicy() {
        // capture the default values of fields that must stay untouched
        FileSize originalSizeCap = rollingPolicy.totalSizeCap;
        boolean originalCleanHistory = rollingPolicy.isCleanHistoryOnStart();
        DummyTimeBasedFileNamingAndTriggeringPolicy<Object> dummy = new DummyTimeBasedFileNamingAndTriggeringPolicy<>();
        // pre‑condition
        assertNull(rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "Initially the triggering policy should be null.");
        // act
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(dummy);
        // assert
        assertSame(dummy, rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "Getter must return the exact instance that was set.");
        assertEquals(originalSizeCap, rollingPolicy.totalSizeCap, "totalSizeCap must remain unchanged after setting the policy.");
        assertEquals(originalCleanHistory, rollingPolicy.isCleanHistoryOnStart(), "cleanHistoryOnStart must remain unchanged after setting the policy.");
    }

    @Test
    @DisplayName("null policy is accepted and results in a null field")
    void acceptsNullPolicy() {
        // set a non‑null policy first to ensure the field really changes
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(mockTriggeringPolicy);
        assertNotNull(rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "Pre‑condition: policy should be non‑null.");
        // act
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(null);
        // assert
        assertNull(rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "Setter should allow null and the getter must return null.");
    }

    @Test
    @DisplayName("multiple invocations overwrite the previous policy")
    void multipleInvocationsReplacePrevious() {
        DummyTimeBasedFileNamingAndTriggeringPolicy<Object> firstPolicy = new DummyTimeBasedFileNamingAndTriggeringPolicy<>();
        DummyTimeBasedFileNamingAndTriggeringPolicy<Object> secondPolicy = new DummyTimeBasedFileNamingAndTriggeringPolicy<>();
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(firstPolicy);
        assertSame(firstPolicy, rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "First assignment must be stored.");
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(secondPolicy);
        assertSame(secondPolicy, rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "Second assignment must overwrite the first one.");
    }

    @Test
    @DisplayName("idempotent reference – setting the same instance repeatedly does not change state")
    void idempotentReference_sameInstanceRepeatedly() {
        DummyTimeBasedFileNamingAndTriggeringPolicy<Object> policy = new DummyTimeBasedFileNamingAndTriggeringPolicy<>();
        // first call
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(policy);
        // capture other fields to ensure they stay the same
        FileSize sizeCapBefore = rollingPolicy.totalSizeCap;
        boolean cleanHistoryBefore = rollingPolicy.isCleanHistoryOnStart();
        // second call with the same instance
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(policy);
        // assertions
        assertSame(policy, rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "Getter must still return the same instance.");
        assertEquals(sizeCapBefore, rollingPolicy.totalSizeCap, "totalSizeCap must not be altered by idempotent call.");
        assertEquals(cleanHistoryBefore, rollingPolicy.isCleanHistoryOnStart(), "cleanHistoryOnStart must not be altered by idempotent call.");
    }

    @Test
    @DisplayName("replace after null – null followed by non‑null works correctly")
    void replaceAfterNull() {
        // first set null
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(null);
        assertNull(rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "After setting null, getter must return null.");
        // then set a real policy
        DummyTimeBasedFileNamingAndTriggeringPolicy<Object> dummy = new DummyTimeBasedFileNamingAndTriggeringPolicy<>();
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(dummy);
        assertSame(dummy, rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "After setting a non‑null policy, getter must return that instance.");
    }

    @Test
    @DisplayName("setter accepts any concrete subclass of TimeBasedFileNamingAndTriggeringPolicy")
    void acceptsSubclassInstance() {
        CustomTimeBasedFileNamingAndTriggeringPolicy<Object> customPolicy = new CustomTimeBasedFileNamingAndTriggeringPolicy<>();
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(customPolicy);
        assertSame(customPolicy, rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "Getter must return the custom subclass instance.");
    }

//     @Test
//     @DisplayName("after start, setter does not re‑initialize unrelated fields")
//     void afterStartDoesNotReinitializeOtherFields() {
//         // configure fields that we will later verify stay unchanged
//         // direct field assignment to avoid setter mismatch
//         rollingPolicy.totalSizeCap = new FileSize("10MB");
//         rollingPolicy.setCleanHistoryOnStart(true);
//         FileSize expectedSizeCap = rollingPolicy.totalSizeCap;
//         boolean expectedCleanHistory = rollingPolicy.isCleanHistoryOnStart();
//         // Spy the policy so that we can stub the potentially complex start() logic
//         TimeBasedRollingPolicy<Object> spyPolicy = Mockito.spy(rollingPolicy);
//         // make start() a no‑op for the purpose of this test
//         Mockito.doNothing().when(spyPolicy).start();
//         // invoke start (no‑op) and then set a new triggering policy
//         spyPolicy.start();
//         DummyTimeBasedFileNamingAndTriggeringPolicy<Object> dummy = new DummyTimeBasedFileNamingAndTriggeringPolicy<>();
//         spyPolicy.setTimeBasedFileNamingAndTriggeringPolicy(dummy);
//         // verify that the new policy is stored
//         assertSame(dummy, spyPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "Policy reference must be updated after start.");
//         // verify that unrelated fields have not been touched by the setter
//         assertEquals(expectedSizeCap, spyPolicy.totalSizeCap, "totalSizeCap must remain the same after calling setter post‑start.");
//         assertEquals(expectedCleanHistory, spyPolicy.isCleanHistoryOnStart(), "cleanHistoryOnStart must remain the same after calling setter post‑start.");
//     }

    @Test
    @DisplayName("multiple rapid assignments – last assignment wins")
    void multipleRapidAssignments() {
        DummyTimeBasedFileNamingAndTriggeringPolicy<Object> policyA = new DummyTimeBasedFileNamingAndTriggeringPolicy<>();
        DummyTimeBasedFileNamingAndTriggeringPolicy<Object> policyB = new DummyTimeBasedFileNamingAndTriggeringPolicy<>();
        DummyTimeBasedFileNamingAndTriggeringPolicy<Object> policyC = new DummyTimeBasedFileNamingAndTriggeringPolicy<>();
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(policyA);
        assertSame(policyA, rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "After first assignment, policyA should be stored.");
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(policyB);
        assertSame(policyB, rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "After second assignment, policyB should overwrite policyA.");
        rollingPolicy.setTimeBasedFileNamingAndTriggeringPolicy(policyC);
        assertSame(policyC, rollingPolicy.getTimeBasedFileNamingAndTriggeringPolicy(), "After third assignment, policyC should be the final stored reference.");
    }
}