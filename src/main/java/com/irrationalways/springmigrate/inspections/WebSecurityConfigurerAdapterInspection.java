package com.irrationalways.springmigrate.inspections;

import com.intellij.codeInspection.AbstractBaseJavaLocalInspectionTool;
import com.intellij.codeInspection.ProblemsHolder;
import com.intellij.psi.*;
import org.jetbrains.annotations.NotNull;

/**
 * Detects classes extending WebSecurityConfigurerAdapter, which was removed
 * in Spring Security 6 / Boot 3+. If still present, it's a migration blocker.
 */
public class WebSecurityConfigurerAdapterInspection extends AbstractBaseJavaLocalInspectionTool {

    private static final String ADAPTER_FQN =
            "org.springframework.security.config.annotation.web.configuration.WebSecurityConfigurerAdapter";

    @Override
    public @NotNull PsiElementVisitor buildVisitor(@NotNull ProblemsHolder holder, boolean isOnTheFly) {
        return new JavaElementVisitor() {
            @Override
            public void visitClass(@NotNull PsiClass aClass) {
                super.visitClass(aClass);

                PsiClassType[] superTypes = aClass.getExtendsListTypes();
                for (PsiClassType superType : superTypes) {
                    PsiClass resolved = superType.resolve();
                    if (resolved != null && ADAPTER_FQN.equals(resolved.getQualifiedName())) {
                        PsiIdentifier nameId = aClass.getNameIdentifier();
                        if (nameId != null) {
                            holder.registerProblem(
                                    nameId,
                                    "WebSecurityConfigurerAdapter is removed in Spring Boot 3+/4. "
                                            + "Migrate to component-based SecurityFilterChain @Bean configuration."
                            );
                        }
                        return;
                    }
                }
            }
        };
    }
}
