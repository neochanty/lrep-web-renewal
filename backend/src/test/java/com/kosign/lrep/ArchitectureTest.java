package com.kosign.lrep;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.kosign.lrep.archfixture.ForbiddenProcessUse;
import static com.tngtech.archunit.library.Architectures.layeredArchitecture;

import com.tngtech.archunit.base.DescribedPredicate;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaMethodCall;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.lang.ArchRule;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * ADR-001 Verification "No shell in process calls" (TM-003, ADR-002 SC-07) and the layering of
 * architecture-overview.md ({@code api} -> {@code service} -> {@code workspace} / {@code process}).
 */
class ArchitectureTest {

    private static JavaClasses classes;

    @BeforeAll
    static void importClasses() {
        classes = new ClassFileImporter()
                .withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
                .importPackages("com.kosign.lrep");
    }

    private static final ArchRule PROCESS_BUILDER_ONLY_IN_GATEWAY =
            noClasses().that().resideOutsideOfPackage("com.kosign.lrep.process..")
                    .should().dependOnClassesThat().haveFullyQualifiedName(ProcessBuilder.class.getName())
                    .because("processes are started only by com.kosign.lrep.process (TM-003)");

    private static final ArchRule NO_RUNTIME_EXEC = noClasses()
            .should().callMethodWhere(DescribedPredicate.describe("Runtime.exec",
                    (JavaMethodCall c) -> c.getTargetOwner().isAssignableTo(Runtime.class)
                            && "exec".equals(c.getName())))
            .because("Runtime.exec splits a command line itself; argument lists go through ProcessGateway (TM-003)");

    @Test
    void onlyTheProcessGatewayUsesProcessBuilder() {
        PROCESS_BUILDER_ONLY_IN_GATEWAY.check(classes);
    }

    @Test
    void nobodyCallsRuntimeExec() {
        NO_RUNTIME_EXEC.check(classes);
    }

    @Test
    void theRulesCatchAViolation() {
        JavaClasses bad = new ClassFileImporter().importClasses(ForbiddenProcessUse.class);
        assertThatThrownBy(() -> PROCESS_BUILDER_ONLY_IN_GATEWAY.check(bad)).isInstanceOf(AssertionError.class);
        assertThatThrownBy(() -> NO_RUNTIME_EXEC.check(bad)).isInstanceOf(AssertionError.class);
    }

    @Test
    void layersAreRespected() {
        ArchRule rule = layeredArchitecture().consideringOnlyDependenciesInLayers()
                .withOptionalLayers(true)
                .layer("Api").definedBy("com.kosign.lrep.api..")
                .layer("Service").definedBy("com.kosign.lrep.service..")
                .layer("Workspace").definedBy("com.kosign.lrep.workspace..")
                .layer("Process").definedBy("com.kosign.lrep.process..")
                .whereLayer("Api").mayNotBeAccessedByAnyLayer()
                .whereLayer("Service").mayOnlyBeAccessedByLayers("Api")
                .whereLayer("Workspace").mayOnlyBeAccessedByLayers("Service")
                .whereLayer("Process").mayOnlyBeAccessedByLayers("Service");
        rule.check(classes);
    }
}
