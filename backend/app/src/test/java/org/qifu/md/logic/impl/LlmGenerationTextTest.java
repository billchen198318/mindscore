package org.qifu.md.logic.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.qifu.md.logic.impl.InsightRecommendationWorkflowServiceImpl.extractGenerationText;

import org.junit.jupiter.api.Test;
import org.qifu.base.exception.ServiceException;
import org.qifu.md.entity.MdLlmProviderConfig;

class LlmGenerationTextTest {
    @Test
    void openAiRequiresNonBlankText() throws ServiceException {
        checkResponse("OPENAI", """
                {"choices":[{"message":{"content":%s}}]}
                """);
    }

    @Test
    void geminiRequiresNonBlankText() throws ServiceException {
        checkResponse("GEMINI", """
                {"candidates":[{"content":{"parts":[{"text":%s}]}}]}
                """);
    }

    private void checkResponse(String type, String template) throws ServiceException {
        MdLlmProviderConfig provider = new MdLlmProviderConfig();
        provider.setProviderType(type);
        assertEquals("Review progress", extractGenerationText(provider, template.formatted("\"Review progress\"")));
        for (String value : new String[]{"null", "\"\"", "\"   \"", "[]", "{}", "42"}) {
            assertThrows(ServiceException.class, () -> extractGenerationText(provider, template.formatted(value)), value);
        }
        for (String body : new String[]{"null", "{}", "invalid"}) {
            assertThrows(ServiceException.class, () -> extractGenerationText(provider, body), body);
        }
    }
}
