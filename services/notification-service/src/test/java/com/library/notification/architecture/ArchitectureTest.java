package com.library.notification.architecture;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.classes;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noFields;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.core.importer.ImportOption;
import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;
import jakarta.persistence.Entity;
import org.springframework.beans.factory.annotation.Autowired;

@AnalyzeClasses(
    packages = "com.library.notification",
    importOptions = ImportOption.DoNotIncludeTests.class)
class ArchitectureTest {

  @ArchTest
  static final ArchRule features_use_only_allowed_packages =
      classes()
          .that()
          .resideInAPackage("..feature..")
          .should()
          .resideInAnyPackage(
              "..feature.*.controller..",
              "..feature.*.service..",
              "..feature.*.repository..",
              "..feature.*.entity..",
              "..feature.*.dto..",
              "..feature.*.mapper..",
              "..feature.*.exception..",
              "..feature.*.event..",
              "..feature.*.scheduler..",
              "..feature.*.client..",
              "..feature.*.messaging..")
          .allowEmptyShould(true);

  @ArchTest
  static final ArchRule controllers_do_not_use_repositories =
      noClasses()
          .that()
          .resideInAPackage("..controller..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..repository..")
          .allowEmptyShould(true);

  @ArchTest
  static final ArchRule controllers_do_not_use_entities =
      noClasses()
          .that()
          .resideInAPackage("..controller..")
          .should()
          .dependOnClassesThat()
          .areAnnotatedWith(Entity.class)
          .allowEmptyShould(true);

  @ArchTest
  static final ArchRule common_does_not_depend_on_features =
      noClasses()
          .that()
          .resideInAPackage("..common..")
          .should()
          .dependOnClassesThat()
          .resideInAPackage("..feature..")
          .allowEmptyShould(true);

  @ArchTest
  static final ArchRule features_are_free_of_cycles =
      slices().matching("..feature.(*)..").should().beFreeOfCycles().allowEmptyShould(true);

  @ArchTest
  static final ArchRule no_field_injection =
      noFields().should().beAnnotatedWith(Autowired.class).allowEmptyShould(true);
}
