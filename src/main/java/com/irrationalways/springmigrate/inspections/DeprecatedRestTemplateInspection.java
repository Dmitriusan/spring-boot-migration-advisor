package com.irrationalways.springmigrate.inspections;

import com.intellij.codeInspection.AbstractBaseJavaLocalInspectionTool;
import com.intellij.codeInspection.ProblemsHolder;
import com.intellij.psi.*;
import com.irrationalways.springmigrate.util.SpringMigrationUtil;
import org.jetbrains.annotations.NotNull;

import java.util.Set;

/**
 * Detects usage of deprecated RestTemplate.exchange() and related methods
 * that are deprecated in favor of RestClient in Spring Boot 4.
 */
public class DeprecatedRestTemplateInspection extends AbstractBaseJavaLocalInspectionTool {

    private static final String REST_TEMPLATE_FQN = "org.springframework.web.client.RestTemplate";

    private static final Set<String> DEPRECATED_METHODS = Set.of(
            "exchange",
            "getForObject",
            "getForEntity",
            "postForObject",
            "postForEntity",
            "postForLocation",
            "put",
            "patchForObject",
            "delete"
    );

    @Override
    public @NotNull PsiElementVisitor buildVisitor(@NotNull ProblemsHolder holder, boolean isOnTheFly) {
        return new JavaElementVisitor() {
            @Override
            public void visitMethodCallExpression(@NotNull PsiMethodCallExpression expression) {
                super.visitMethodCallExpression(expression);

                String methodName = expression.getMethodExpression().getReferenceName();
                if (methodName == null || !DEPRECATED_METHODS.contains(methodName)) return;

                String ownerFqn = SpringMigrationUtil.resolveMethodOwnerFqn(expression);
                if (!REST_TEMPLATE_FQN.equals(ownerFqn)) return;

                holder.registerProblem(
                        expression.getMethodExpression(),
                        "RestTemplate." + methodName + "() is deprecated in Spring Boot 4. "
                                + "Consider migrating to RestClient (synchronous) or WebClient (reactive)."
                );
            }
        };
    }
}
