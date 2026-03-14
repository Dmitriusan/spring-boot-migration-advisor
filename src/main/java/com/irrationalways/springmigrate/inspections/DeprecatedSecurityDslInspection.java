package com.irrationalways.springmigrate.inspections;

import com.intellij.codeInspection.AbstractBaseJavaLocalInspectionTool;
import com.intellij.codeInspection.ProblemsHolder;
import com.intellij.psi.*;
import com.irrationalways.springmigrate.util.SpringMigrationUtil;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

/**
 * Detects deprecated Spring Security DSL methods that are removed in Spring Boot 4:
 * - authorizeRequests() → authorizeHttpRequests()
 * - antMatchers() → requestMatchers()
 * - mvcMatchers() → requestMatchers()
 * - regexMatchers() → requestMatchers()
 */
public class DeprecatedSecurityDslInspection extends AbstractBaseJavaLocalInspectionTool {

    private static final Map<String, String> DEPRECATED_METHODS = Map.of(
            "authorizeRequests", "authorizeHttpRequests()",
            "antMatchers", "requestMatchers()",
            "mvcMatchers", "requestMatchers()",
            "regexMatchers", "requestMatchers()"
    );

    @Override
    public @NotNull PsiElementVisitor buildVisitor(@NotNull ProblemsHolder holder, boolean isOnTheFly) {
        return new JavaElementVisitor() {
            @Override
            public void visitMethodCallExpression(@NotNull PsiMethodCallExpression expression) {
                super.visitMethodCallExpression(expression);

                String methodName = expression.getMethodExpression().getReferenceName();
                if (methodName == null || !DEPRECATED_METHODS.containsKey(methodName)) return;

                // Verify it's actually a Spring Security method
                String ownerFqn = SpringMigrationUtil.resolveMethodOwnerFqn(expression);
                if (ownerFqn == null) return;
                if (!ownerFqn.startsWith("org.springframework.security.")) return;

                PsiElement nameElement = expression.getMethodExpression().getReferenceNameElement();
                if (nameElement == null) return;

                String replacement = DEPRECATED_METHODS.get(methodName);
                holder.registerProblem(
                        nameElement,
                        methodName + "() is removed in Spring Boot 4 — use " + replacement + " instead."
                );
            }
        };
    }
}
