package ch.qos.logback.core.spi;

import java.util.Iterator;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.helpers.NOPAppender;
import java.lang.reflect.Field;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import static org.mockito.Mockito.*;
import ch.qos.logback.core.util.COWArrayList;

@ExtendWith(MockitoExtension.class)
class AppenderAttachableImpl_getAppender_Test {

    /**
     * The object under test.
     */
    private AppenderAttachableImpl<TestEvent> aai;

    /**
     * Simple event class used by the generic type parameter.
     */
    private static class TestEvent {
        // No fields needed for these tests.
    }

    @BeforeEach
    void setupBeforeEach() {
        aai = new AppenderAttachableImpl<>();
    }

    @AfterEach
    void teardownAfterEach() {
        aai = null;
    }

    /**
     * Helper that counts the number of attached appenders using the public iterator.
     */
    private int countAppenders() {
        Iterator<Appender<TestEvent>> it = aai.iteratorForAppenders();
        int cnt = 0;
        while (it.hasNext()) {
            cnt++;
            it.next();
        }
        return cnt;
    }

    @Test
    void getAppenderReturnsNullWhenNameIsNull() {
        // Given: a fresh AppenderAttachableImpl with no appenders.
        // When
        Appender<TestEvent> result = aai.getAppender(null);
        // Then
        assertNull(result, "Expected null when name argument is null");
    }

    @Test
    void getAppenderFindsExistingAppenderByName() {
        // Given
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("myAppender");
        appender.start();
        aai.addAppender(appender);
        // When
        Appender<TestEvent> found = aai.getAppender("myAppender");
        // Then
        assertNotNull(found, "Appender should be found");
        assertSame(appender, found, "Returned appender should be the same instance that was added");
    }

    @Test
    void getAppenderReturnsNullWhenNameNotPresent() {
        // Given
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("existing");
        appender.start();
        aai.addAppender(appender);
        // When
        Appender<TestEvent> result = aai.getAppender("nonExisting");
        // Then
        assertNull(result, "Should return null when no appender matches the name");
    }

    @Test
    void getAppenderDoesNotAlterAppenderCollection() {
        // Given: two distinct appenders
        NOPAppender<TestEvent> first = new NOPAppender<>();
        first.setName("first");
        first.start();
        NOPAppender<TestEvent> second = new NOPAppender<>();
        second.setName("second");
        second.start();
        aai.addAppender(first);
        aai.addAppender(second);
        int countBefore = countAppenders();
        // When: call getAppender (both existent and non‑existent names)
        aai.getAppender("first");
        aai.getAppender("doesNotExist");
        // Then: the number of attached appenders must stay the same
        int countAfter = countAppenders();
        assertEquals(countBefore, countAfter, "Calling getAppender must not modify the collection");
    }

    @Test
    void testGetAppenderWhenListIsEmpty() {
        // No appenders have been added.
        Appender<TestEvent> result = aai.getAppender("anyName");
        assertNull(result, "When the internal list is empty, any non‑null name must return null");
    }

    @Test
    void testGetAppenderReturnsFirstMatchingWhenMultipleWithSameName() {
        // Two appenders with the same logical name.
        NOPAppender<TestEvent> first = new NOPAppender<>();
        first.setName("duplicate");
        first.start();
        NOPAppender<TestEvent> second = new NOPAppender<>();
        second.setName("duplicate");
        second.start();
        aai.addAppender(first);
        aai.addAppender(second);
        Appender<TestEvent> found = aai.getAppender("duplicate");
        assertNotNull(found, "Appender should be found");
        assertSame(first, found, "When multiple appenders share a name, the first one added must be returned");
    }

    @Test
    void testGetAppenderCaseSensitive() {
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("CaseSensitive");
        appender.start();
        aai.addAppender(appender);
        // Search with a different case – should not match.
        Appender<TestEvent> result = aai.getAppender("casesensitive");
        assertNull(result, "Appender names are case‑sensitive; mismatched case must yield null");
    }

    @Test
    void testGetAppenderWithEmptyStringName() {
        NOPAppender<TestEvent> appender = new NOPAppender<>();
        appender.setName("");
        appender.start();
        aai.addAppender(appender);
        Appender<TestEvent> result = aai.getAppender("");
        assertNotNull(result, "Appender with empty string name should be retrievable");
        assertSame(appender, result, "Returned instance must be the exact one that was added");
    }

    @Test
    void testGetAppenderWhenAppenderIsNull() throws Exception {
        // Inject a null entry directly into the internal COWArrayList via reflection.
        Field listField = AppenderAttachableImpl.class.getDeclaredField("appenderList");
        listField.setAccessible(true);
        @SuppressWarnings("unchecked")
        COWArrayList<Appender<TestEvent>> list = (COWArrayList<Appender<TestEvent>>) listField.get(aai);
        // simulate a faulty addAppender that inserted null
        list.add(null);
        // The method should throw a NullPointerException when it attempts to call getName()
        // on the null entry.
        assertThrows(NullPointerException.class, () -> aai.getAppender("anyName"), "Iterating over a null appender should raise NullPointerException");
    }

    @Test
    void testGetAppenderWhenAppenderNameThrowsException() {
        // Create a mock appender whose getName() throws IllegalStateException.
        @SuppressWarnings("unchecked")
        Appender<TestEvent> faultyAppender = mock(Appender.class);
        when(faultyAppender.getName()).thenThrow(new IllegalStateException("boom"));
        // The mock is a valid object, so addAppender will accept it.
        aai.addAppender(faultyAppender);
        // The exception must propagate out of getAppender.
        IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> aai.getAppender("trigger"), "Exception from appender.getName() should propagate");
        assertEquals("boom", thrown.getMessage());
    }
}
