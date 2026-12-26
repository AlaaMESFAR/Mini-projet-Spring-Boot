package spring.stages.security;

import org.springframework.boot.diagnostics.AbstractFailureAnalyzer;
import org.springframework.boot.diagnostics.FailureAnalysis;

// Spring Boot shows this short message instead of a long stack trace.
// It finds this class in META-INF/spring.factories.
public class SecretInvalideAnalyzer extends AbstractFailureAnalyzer<SecretInvalideException> {

    @Override
    protected FailureAnalysis analyze(Throwable rootFailure, SecretInvalideException cause) {
        return new FailureAnalysis(cause.getMessage(),
                "Mettez dans .env une ligne JWT_SECRET avec un texte au hasard de 32 signes minimum.", cause);
    }
}
