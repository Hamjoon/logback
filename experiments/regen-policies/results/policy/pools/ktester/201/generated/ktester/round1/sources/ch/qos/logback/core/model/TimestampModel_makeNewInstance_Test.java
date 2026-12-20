package ch.qos.logback.core.model;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.ArrayList;
import java.util.List;

@ExtendWith(MockitoExtension.class)
class TimestampModel_makeNewInstance_Test {

    @Test
    void makeNewInstanceCreatesDistinctObjectWithDefaultState() {
        // given: a fully populated TimestampModel instance
        TimestampModel original = new TimestampModel();
        original.setKey("myKey");
        original.setDatePattern("yyyy-MM-dd");
        original.setTimeReference("system");
        original.setScopeStr("global");
        // when: a new instance is created via the protected factory method
        TimestampModel newInstance = original.makeNewInstance();
        // then: the new instance is a distinct object of the correct type
        assertNotNull(newInstance, "makeNewInstance should not return null");
        assertNotSame(original, newInstance, "makeNewInstance should return a different instance");
        assertTrue(newInstance instanceof TimestampModel, "Returned object should be a TimestampModel");
        // and: its state is the default (all fields null)
        assertNull(newInstance.getKey(), "Key should be null in a fresh instance");
        assertNull(newInstance.getDatePattern(), "datePattern should be null in a fresh instance");
        assertNull(newInstance.getTimeReference(), "timeReference should be null in a fresh instance");
        assertNull(newInstance.getScopeStr(), "scopeStr should be null in a fresh instance");
        // and: it is not equal to the original (since the fields differ)
        assertNotEquals(original, newInstance, "Fresh instance should not be equal to the populated original");
    }

    /**
     * Parameterized test that calls {@code makeNewInstance()} multiple times
     * (1 and 2 as defined by the JSON test cases) and checks that each
     * returned object:
     * <ul>
     *   <li>is non‑null</li>
     *   <li>has all its fields set to {@code null}</li>
     *   <li>is a distinct instance from the others created in the same test run</li>
     * </ul>
     *
     * @param callCount number of successive calls to {@code makeNewInstance()}
     */
    @ParameterizedTest(name = "makeNewInstance called {0} time(s) returns distinct fresh instances")
    @ValueSource(ints = { 1, 2 })
    void makeNewInstanceCreatesFreshInstances(int callCount) {
        // given: a populated model to ensure the factory does not copy state
        TimestampModel original = new TimestampModel();
        original.setKey("populatedKey");
        original.setDatePattern("dd/MM/yyyy");
        original.setTimeReference("system");
        original.setScopeStr("local");
        // when: we invoke makeNewInstance() repeatedly
        List<TimestampModel> instances = new ArrayList<>();
        for (int i = 0; i < callCount; i++) {
            instances.add(original.makeNewInstance());
        }
        // then: we have the expected number of instances
        assertEquals(callCount, instances.size(), "Number of created instances should match the call count");
        // and: each instance is non‑null and has default (null) state
        for (TimestampModel tm : instances) {
            assertNotNull(tm, "makeNewInstance should not return null");
            assertNull(tm.getKey(), "Key should be null in a fresh instance");
            assertNull(tm.getDatePattern(), "datePattern should be null in a fresh instance");
            assertNull(tm.getTimeReference(), "timeReference should be null in a fresh instance");
            assertNull(tm.getScopeStr(), "scopeStr should be null in a fresh instance");
        }
        // and: all instances are distinct objects (no reuse)
        for (int i = 0; i < instances.size(); i++) {
            for (int j = i + 1; j < instances.size(); j++) {
                assertNotSame(instances.get(i), instances.get(j), "Instances returned from successive makeNewInstance calls must be distinct");
            }
        }
    }
}
