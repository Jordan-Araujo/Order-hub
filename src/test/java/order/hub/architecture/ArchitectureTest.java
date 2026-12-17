package order.hub.architecture;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;

@AnalyzeClasses(packages = "order.hub", importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

    @ArchTest
    static final ArchRule domainMustNotDependOnFrameworks =
            noClasses().that()
                    .resideInAPackage("order.hub.domain..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("org.springframework..", "jakarta.persistence..");

    @ArchTest
    static final ArchRule domainMustNotDependOnExternalLayers =
            noClasses().that()
                    .resideInAPackage("order.hub.domain..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("order.hub.application..", "order.hub.adapter..", "order.hub.config..");

    @ArchTest
    static final ArchRule applicationMustNotDependOnAdapters =
            noClasses().that()
                    .resideInAPackage("order.hub.application..")
                    .should().dependOnClassesThat()
                    .resideInAnyPackage("order.hub.adapter..");
}
