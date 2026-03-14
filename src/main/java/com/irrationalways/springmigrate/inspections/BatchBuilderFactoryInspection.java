package com.irrationalways.springmigrate.inspections;

import com.intellij.codeInspection.AbstractBaseJavaLocalInspectionTool;
import com.intellij.codeInspection.ProblemsHolder;
import com.intellij.psi.*;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

/**
 * Detects usage of removed Spring Batch factory classes:
 * - JobBuilderFactory → use new JobBuilder(name, jobRepository)
 * - StepBuilderFactory → use new StepBuilder(name, jobRepository)
 *
 * These were deprecated in Spring Batch 5.0 and removed in 5.2 (Boot 4).
 */
public class BatchBuilderFactoryInspection extends AbstractBaseJavaLocalInspectionTool {

    private static final Set<String> REMOVED_FACTORIES = Set.of(
            "org.springframework.batch.core.configuration.annotation.JobBuilderFactory",
            "org.springframework.batch.core.configuration.annotation.StepBuilderFactory"
    );

    @Override
    public @NotNull PsiElementVisitor buildVisitor(@NotNull ProblemsHolder holder, boolean isOnTheFly) {
        return new JavaElementVisitor() {
            @Override
            public void visitField(@NotNull PsiField field) {
                checkType(field.getType(), field, holder);
            }

            @Override
            public void visitParameter(@NotNull PsiParameter parameter) {
                checkType(parameter.getType(), parameter, holder);
            }

            @Override
            public void visitLocalVariable(@NotNull PsiLocalVariable variable) {
                checkType(variable.getType(), variable, holder);
            }
        };
    }

    private static void checkType(PsiType type, PsiElement element, ProblemsHolder holder) {
        if (!(type instanceof PsiClassType classType)) return;
        PsiClass resolved = classType.resolve();
        if (resolved == null) return;
        String fqn = resolved.getQualifiedName();
        if (fqn == null || !REMOVED_FACTORIES.contains(fqn)) return;

        String shortName = resolved.getName();
        holder.registerProblem(
                element instanceof PsiVariable v && v.getTypeElement() != null
                        ? v.getTypeElement()
                        : element,
                shortName + " is removed in Spring Batch 5.2 / Boot 4. "
                        + "Use " + (fqn.contains("Job") ? "new JobBuilder(name, jobRepository)"
                        : "new StepBuilder(name, jobRepository)") + " instead."
        );
    }
}
