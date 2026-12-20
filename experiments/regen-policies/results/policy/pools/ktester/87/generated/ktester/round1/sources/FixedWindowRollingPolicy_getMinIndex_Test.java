package ch.qos.logback.core.rolling;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;

@ExtendWith(MockitoExtension.class)
class FixedWindowRollingPolicy_getMinIndex_Test {

    private FixedWindowRollingPolicy policy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance for each test to avoid state leakage
        policy = new FixedWindowRollingPolicy();
    }

    @AfterEach
    void teardownAfterEach() {
        // Help GC and make sure no leftover state interferes with other tests
        policy = null;
    }

    private static Stream<Arguments> minIndexProvider() {
        return Stream.of(// normal positive value
        Arguments.of(5, 5), // lower boundary (zero)
        Arguments.of(0, 0), // negative value
        Arguments.of(-3, -3), // upper integer boundary
        Arguments.of(Integer.MAX_VALUE, Integer.MAX_VALUE), // lower integer boundary
        Arguments.of(Integer.MIN_VALUE, Integer.MIN_VALUE));
    }

    @Test
    void getMinIndex_returnsDefaultValue() {
        // given: a newly constructed FixedWindowRollingPolicy (handled in @BeforeEach)
        // when:
        int minIndex = policy.getMinIndex();
        // then:
        assertEquals(1, minIndex, "The default minIndex should be 1 as defined by the constructor");
    }

    @Test
    void getMinIndex_reflectsValueSetViaSetter() {
        // given:
        int newMin = 3;
        policy.setMinIndex(newMin);
        // when:
        int minIndex = policy.getMinIndex();
        // then:
        assertEquals(newMin, minIndex, "getMinIndex should return the value previously set via setMinIndex");
    }

    @ParameterizedTest(name = "{index}: setMinIndex({0}) → getMinIndex() == {1}")
    @MethodSource("minIndexProvider")
    void getMinIndex_variousSetValues(int setValue, int expected) {
        policy.setMinIndex(setValue);
        assertEquals(expected, policy.getMinIndex(), "Getter should return exactly the value that was set, without validation");
    }

    @Test
    void getMinIndex_afterStartAndSet() {
        // start() normally requires a full configuration; we stub it out.
        FixedWindowRollingPolicy spyPolicy = Mockito.spy(new FixedWindowRollingPolicy());
        Mockito.doNothing().when(spyPolicy).start();
        // invoke start first
        spyPolicy.start();
        // then set a new value
        spyPolicy.setMinIndex(8);
        assertEquals(8, spyPolicy.getMinIndex(), "Setter should work after the policy has been started");
    }

    @Test
    void getMinIndex_setAfterStartShouldPersist() {
        FixedWindowRollingPolicy spyPolicy = Mockito.spy(new FixedWindowRollingPolicy());
        Mockito.doNothing().when(spyPolicy).start();
        spyPolicy.start();
        spyPolicy.setMinIndex(10);
        assertEquals(10, spyPolicy.getMinIndex(), "After start, setting minIndex should be reflected by the getter");
    }

    @Test
    void getMinIndex_rolloverDoesNotChangeValue() throws Exception {
        // rollover may touch the file system – we stub it out.
        FixedWindowRollingPolicy spyPolicy = Mockito.spy(new FixedWindowRollingPolicy());
        Mockito.doNothing().when(spyPolicy).rollover();
        spyPolicy.setMinIndex(6);
        // invoke rollover
        spyPolicy.rollover();
        assertEquals(6, spyPolicy.getMinIndex(), "Rollover must not modify the stored minIndex");
    }

    @Test
    void getMinIndex_multipleSetCalls() {
        policy.setMinIndex(2);
        policy.setMinIndex(4);
        assertEquals(4, policy.getMinIndex(), "The most recent setMinIndex should overwrite previous values");
    }

    @Test
    void getMinIndex_ignoresMaxIndexRelation() {
        // setMaxIndex is part of the public API; we just call it.
        policy.setMaxIndex(5);
        policy.setMinIndex(10);
        assertEquals(10, policy.getMinIndex(), "Getter does not enforce any relationship with maxIndex");
    }

    @Test
    void getMinIndex_unrelatedMethodDoesNotChangeValue() {
        // Stub getActiveFileName to avoid internal logic.
        FixedWindowRollingPolicy spyPolicy = Mockito.spy(new FixedWindowRollingPolicy());
        Mockito.doReturn("dummy.log").when(spyPolicy).getActiveFileName();
        spyPolicy.setMinIndex(3);
        // unrelated call
        String fileName = spyPolicy.getActiveFileName();
        assertEquals("dummy.log", fileName);
        assertEquals(3, spyPolicy.getMinIndex(), "Calling an unrelated method must not affect the stored minIndex");
    }
}