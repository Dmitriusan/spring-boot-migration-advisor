package com.irrationalways.springmigrate.advisor;

import com.intellij.credentialStore.CredentialAttributes;
import com.intellij.credentialStore.CredentialAttributesKt;
import com.intellij.credentialStore.Credentials;
import com.intellij.ide.passwordSafe.PasswordSafe;
import com.intellij.openapi.application.ApplicationManager;
import com.intellij.openapi.components.PersistentStateComponent;
import com.intellij.openapi.components.State;
import com.intellij.openapi.components.Storage;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Persistent settings for the AI Advisor feature.
 *
 * <p><b>Security:</b> The API key is stored in the IDE's secure credential store
 * (OS keychain on macOS, libsecret/KWallet on Linux, Credential Manager on Windows)
 * — never in plain text on disk. The key is sent exclusively to the user's chosen
 * AI provider endpoint and nowhere else.</p>
 */
@State(name = "SpringMigrationAiAdvisor", storages = @Storage("springMigrationAdvisor.xml"))
public class AiAdvisorSettings implements PersistentStateComponent<AiAdvisorSettings.State> {

    private static final String CREDENTIAL_SERVICE = "com.irrationalways.springmigrate.ai-api-key";

    private State myState = new State();

    public static AiAdvisorSettings getInstance() {
        return ApplicationManager.getApplication().getService(AiAdvisorSettings.class);
    }

    @Override
    public @Nullable State getState() {
        return myState;
    }

    @Override
    public void loadState(@NotNull State state) {
        myState = state;
    }

    // ── API Key (stored in secure credential store, NOT in XML) ──

    @NotNull
    public String getApiKey() {
        CredentialAttributes attr = createCredentialAttributes();
        Credentials credentials = PasswordSafe.getInstance().get(attr);
        return credentials != null && credentials.getPasswordAsString() != null
                ? credentials.getPasswordAsString()
                : "";
    }

    public void setApiKey(@NotNull String apiKey) {
        CredentialAttributes attr = createCredentialAttributes();
        PasswordSafe.getInstance().set(attr, new Credentials("api-key", apiKey));
    }

    private static CredentialAttributes createCredentialAttributes() {
        return new CredentialAttributes(
                CredentialAttributesKt.generateServiceName("SpringMigrationAdvisor", CREDENTIAL_SERVICE)
        );
    }

    // ── Other settings (safe to store in XML) ──

    public AiProvider getProvider() { return myState.provider; }
    public void setProvider(AiProvider provider) { myState.provider = provider; }

    public String getApiEndpoint() { return myState.apiEndpoint; }
    public void setApiEndpoint(String endpoint) { myState.apiEndpoint = endpoint; }

    public String getModel() { return myState.model; }
    public void setModel(String model) { myState.model = model; }

    public boolean isEnabled() { return myState.enabled; }
    public void setEnabled(boolean enabled) { myState.enabled = enabled; }

    public enum AiProvider {
        OPENAI("OpenAI", "https://api.openai.com/v1/chat/completions", "gpt-4o"),
        ANTHROPIC("Anthropic", "https://api.anthropic.com/v1/messages", "claude-sonnet-4-20250514"),
        CUSTOM("Custom (OpenAI-compatible)", "", "");

        public final String displayName;
        public final String defaultEndpoint;
        public final String defaultModel;

        AiProvider(String displayName, String defaultEndpoint, String defaultModel) {
            this.displayName = displayName;
            this.defaultEndpoint = defaultEndpoint;
            this.defaultModel = defaultModel;
        }
    }

    /** Non-sensitive settings only. API key is stored separately in PasswordSafe. */
    public static class State {
        public boolean enabled = false;
        public AiProvider provider = AiProvider.OPENAI;
        public String apiEndpoint = AiProvider.OPENAI.defaultEndpoint;
        public String model = AiProvider.OPENAI.defaultModel;
    }
}
