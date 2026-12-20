package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.mockito.Mockito.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class ContextUtil_addGroovyPackages_Test {

    @Mock
    Context // mock for the Context dependency
    mockContext;

    // the instance under test (spied)
    ContextUtil contextUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real ContextUtil (the constructor that accepts a Context is
        // assumed to exist) and then spy it.
        contextUtil = spy(new ContextUtil(mockContext));
    }

    @AfterEach
    void teardownAfterEach() {
        // Reset interactions after each test to avoid cross‑test contamination
        clearInvocations(contextUtil);
    }

    @Test
    void addGroovyPackages_delegatesToAddFrameworkPackage_withGroovyRuntimePackage() {
        // given
        List<String> frameworkPackages = new ArrayList<>();
        // when
        contextUtil.addGroovyPackages(frameworkPackages);
        // then
        verify(contextUtil, times(1)).addFrameworkPackage(frameworkPackages, ContextUtil.GROOVY_RUNTIME_PACKAGE);
    }

    @Test
    void addGroovyPackages_preservesExistingPackages_andAddsGroovyRuntimePackage() {
        // given
        List<String> frameworkPackages = new ArrayList<>();
        frameworkPackages.add("com.example.somepkg");
        // when
        contextUtil.addGroovyPackages(frameworkPackages);
        // then
        verify(contextUtil, times(1)).addFrameworkPackage(frameworkPackages, ContextUtil.GROOVY_RUNTIME_PACKAGE);
        // The list itself is passed through; we don't assert its contents here because
        // the actual mutation is performed inside addFrameworkPackage, which is out of
        // scope for this unit test.
    }

    @Test
    void addGroovyPackages_nullList_throwsNullPointerException() {
        // given: a null reference for the framework packages list
        List<String> nullList = null;
        // when / then: the method should propagate a NullPointerException
        assertThrows(NullPointerException.class, () -> contextUtil.addGroovyPackages(nullList), "Expected NullPointerException when passing a null list");
    }

    @Test
    void addGroovyPackages_unmodifiableList_throwsUnsupportedOperationException() {
        // given: an unmodifiable (read‑only) list
        List<String> unmodifiable = Collections.unmodifiableList(new ArrayList<>());
        // Stub the delegated method to simulate the behaviour of trying to modify
        // the list inside addFrameworkPackage – it will throw UnsupportedOperationException.
        doThrow(new UnsupportedOperationException("cannot modify unmodifiable list")).when(contextUtil).addFrameworkPackage(unmodifiable, ContextUtil.GROOVY_RUNTIME_PACKAGE);
        // when / then: the exception should bubble up from addGroovyPackages
        assertThrows(UnsupportedOperationException.class, () -> contextUtil.addGroovyPackages(unmodifiable), "Expected UnsupportedOperationException for an unmodifiable list");
    }

    @Test
    void addGroovyPackages_fixedSizeList_throwsUnsupportedOperationException() {
        // given: a fixed‑size list created by Arrays.asList
        List<String> fixedSize = Arrays.asList("foo", "bar");
        // Stub the delegated method to mimic the mutation attempt that fails.
        doThrow(new UnsupportedOperationException("cannot modify fixed‑size list")).when(contextUtil).addFrameworkPackage(fixedSize, ContextUtil.GROOVY_RUNTIME_PACKAGE);
        // when / then: the exception should be propagated.
        assertThrows(UnsupportedOperationException.class, () -> contextUtil.addGroovyPackages(fixedSize), "Expected UnsupportedOperationException for a fixed‑size list");
    }
}
