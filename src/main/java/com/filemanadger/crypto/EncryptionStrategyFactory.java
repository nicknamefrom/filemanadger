package com.filemanadger.crypto;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

import java.io.InputStream;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class EncryptionStrategyFactory {

    private final Map<EncryptionAlgorithm, EncryptionStrategy> strategies = new EnumMap<>(EncryptionAlgorithm.class);
    private final ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());

    @Value("${app.crypto.rules-path}")
    private Resource rulesResource;

    private volatile EncryptionRulesConfig rulesConfig;

    public EncryptionStrategyFactory(
            AesGcmEncryptionStrategy aes,
            GostEncryptionStrategy gost,
            ChaCha20EncryptionStrategy chacha
    ) {
        strategies.put(EncryptionAlgorithm.AES_256_GCM, aes);
        strategies.put(EncryptionAlgorithm.GOST_28147_89, gost);
        strategies.put(EncryptionAlgorithm.CHACHA20_POLY1305, chacha);
    }

    @PostConstruct
    void loadRules() {
        reloadRules();
    }

    public synchronized void reloadRules() {
        try (InputStream in = rulesResource.getInputStream()) {
            rulesConfig = yamlMapper.readValue(in, EncryptionRulesConfig.class);
            rulesConfig.getRules().sort(Comparator.comparingInt(EncryptionRulesConfig.EncryptionRule::getPriority));
            log.info("Loaded {} encryption rules, default={}", rulesConfig.getRules().size(), rulesConfig.getDefaultAlgorithm());
        } catch (Exception e) {
            throw new IllegalStateException("Failed to load encryption rules from " + rulesResource, e);
        }
    }

    public EncryptionStrategy selectStrategy(EncryptionContext context) {
        return getStrategy(resolveAlgorithm(context));
    }

    public EncryptionStrategy getStrategy(EncryptionAlgorithm algorithm) {
        EncryptionStrategy strategy = strategies.get(algorithm);
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown algorithm: " + algorithm);
        }
        return strategy;
    }

    public EncryptionAlgorithm resolveAlgorithm(EncryptionContext context) {
        List<EncryptionRulesConfig.EncryptionRule> rules = rulesConfig.getRules();
        for (EncryptionRulesConfig.EncryptionRule rule : rules) {
            if (matches(rule.getConditions(), context)) {
                return rule.getAlgorithm();
            }
        }
        return rulesConfig.getDefaultAlgorithm();
    }

    private boolean matches(EncryptionRulesConfig.RuleConditions c, EncryptionContext ctx) {
        if (c == null) {
            return true;
        }
        if (c.getAccessLevelEq() != null && ctx.accessLevel() != c.getAccessLevelEq()) {
            return false;
        }
        if (c.getAccessLevelGte() != null && ctx.accessLevel() < c.getAccessLevelGte()) {
            return false;
        }
        if (c.getFileSizeGt() != null && ctx.fileSizeBytes() <= c.getFileSizeGt()) {
            return false;
        }
        if (c.getDeviceContains() != null && !c.getDeviceContains().isEmpty()) {
            String ua = ctx.deviceType();
            boolean any = c.getDeviceContains().stream().anyMatch(ua::contains);
            if (!any) {
                return false;
            }
        }
        if (c.getMediaTypeStartsWith() != null) {
            String mt = ctx.mediaType() == null ? "" : ctx.mediaType();
            if (!mt.startsWith(c.getMediaTypeStartsWith())) {
                return false;
            }
        }
        return true;
    }
}
