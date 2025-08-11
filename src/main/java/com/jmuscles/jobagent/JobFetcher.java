package com.jmuscles.jobagent;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Component;

@Component
public class JobFetcher {

	/**
	 * Very simple scraping: user provides search result pages that contain job
	 * cards with <a href="...">. You will likely need to customize selectors for
	 * LinkedIn/Indeed etc. This is intentionally generic.
	 */
	public List<JobListing> fetchFromUrl(String url) {
		List<JobListing> results = new ArrayList<>();
		try {
			Document doc = Jsoup.connect(url).userAgent("Mozilla/5.0 (compatible; JobAgent/1.0)").timeout(10_000).get();

			// Generic attempt: find links that look like job postings
			Elements links = doc.select("a[href]");
			for (Element a : links) {
				String href = a.absUrl("href");
				String text = a.text();
				if (text == null || text.isBlank())
					continue;
				// crude filter: title contains Java or Architect or Senior or Lead
				String lower = text.toLowerCase();
				if (lower.contains("java") || lower.contains("architect") || lower.contains("senior")
						|| lower.contains("lead")) {
					// Avoid duplicates
					if (href == null || href.isBlank())
						continue;
					JobListing jl = new JobListing(generateId(href), text, href, null);
					results.add(jl);
				}
			}

		} catch (Exception e) {
			e.printStackTrace();
		}
		return dedupe(results);
	}

	private String generateId(String url) {
		return Integer.toHexString(url.hashCode());
	}

	private List<JobListing> dedupe(List<JobListing> in) {
		Map<String, JobListing> m = new LinkedHashMap<>();
		for (JobListing j : in)
			m.putIfAbsent(j.getId(), j);
		return new ArrayList<>(m.values());
	}

	public static class JobListing {
		private String id;
		private String title;
		private String url;
		private String description;

		public JobListing(String id, String title, String url, String description) {
			this.id = id;
			this.title = title;
			this.url = url;
			this.description = description;
		}

		public String getId() {
			return id;
		}

		public String getTitle() {
			return title;
		}

		public String getUrl() {
			return url;
		}

		public String getDescription() {
			return description;
		}

		public void setDescription(String d) {
			this.description = d;
		}
	}

}
