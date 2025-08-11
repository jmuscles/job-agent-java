package com.jmuscles.jobagent;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import com.fasterxml.jackson.databind.ObjectMapper;

@Component
public class OpenAIClassifier {
	@Value("${openai.api.key}")
	private String openaiKey;

	@Value("${openai.model:gpt-4o-mini}")
	private String model;

	private final ObjectMapper mapper = new ObjectMapper();

	public boolean isMatch(JobFetcher.JobListing job, String candidateProfile) {
		try (CloseableHttpClient client = HttpClients.createDefault()) {
			HttpPost post = new HttpPost("https://api.openai.com/v1/chat/completions");
			post.addHeader("Authorization", "Bearer " + openaiKey);
			post.addHeader("Content-Type", "application/json");

			String systemPrompt = "You are an expert technical recruiter. Answer only in JSON: {\"match\":true|false, \"score\":0-100, \"reason\":\"...\"}";
			String userPrompt = "Candidate profile:\n" + candidateProfile + "\n\nJob posting title and url:\n"
					+ job.getTitle() + "\n" + job.getUrl()
					+ "\n\nTask: decide whether this job matches the candidate's background (Java, Spring Boot, Microservices, Cloud, Architect/Lead).";

			Map<String, Object> message1 = Map.of("role", "system", "content", systemPrompt);
			Map<String, Object> message2 = Map.of("role", "user", "content", userPrompt);

			Map<String, Object> payload = new HashMap<>();
			payload.put("model", model);
			payload.put("messages", List.of(message1, message2));
			payload.put("temperature", 0.0);
			payload.put("max_tokens", 200);

			StringEntity entity = new StringEntity(mapper.writeValueAsString(payload), "UTF-8");
			post.setEntity(entity);

			var resp = client.execute(post, r -> {
				var e = r.getEntity();
				if (e == null)
					return null;
				return mapper.readTree(e.getContent());
			});

			if (resp == null)
				return false;
			var content = resp.at("/choices/0/message/content").asText();
			// try to parse JSON output or fallback to searching text
			try {
				var node = mapper.readTree(content);
				boolean match = node.has("match") && node.get("match").asBoolean(false);
				return match;
			} catch (Exception ex) {
				// fallback: if content contains 'true' or 'yes'
				String lower = content.toLowerCase();
				if (lower.contains("true") || lower.contains("yes") || lower.contains("match\":true"))
					return true;
				return false;
			}

		} catch (Exception e) {
			e.printStackTrace();
			return false;
		}
	}
}
