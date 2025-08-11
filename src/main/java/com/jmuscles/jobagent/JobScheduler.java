package com.jmuscles.jobagent;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;

@Component
public class JobScheduler {

	@Value("${agent.job.search.urls}")
	private String searchUrls;

	@Value("${agent.run.interval.millis:3600000}")
	private long intervalMillis;

	@Value("${candidate.profile:}")
	private String candidateProfile;

	private final JobFetcher fetcher;
	private final OpenAIClassifier classifier;
	private final AlertService alertService;
	private final JobRepository repo;

	@Autowired
	public JobScheduler(JobFetcher fetcher, OpenAIClassifier classifier, AlertService alertService,
			JobRepository repo) {
		this.fetcher = fetcher;
		this.classifier = classifier;
		this.alertService = alertService;
		this.repo = repo;
	}

	@PostConstruct
	public void init() {
		if (candidateProfile == null || candidateProfile.isBlank()) {
			// default candidate profile (customize)
			candidateProfile = "Manish: Java, Spring Boot, Microservices, AWS, 25 years experience, prefers Architect/Lead roles, USA-based";
		}
	}

	@Scheduled(fixedDelayString = "${agent.run.interval.millis}")
	public void runAgent() {
		System.out.println("Agent run started at " + new Date());
		String[] urls = searchUrls.split(",");
		for (String url : urls) {
			url = url.trim();
			if (url.isEmpty())
				continue;
			List<JobFetcher.JobListing> jobs = fetcher.fetchFromUrl(url);
			for (JobFetcher.JobListing job : jobs) {
				boolean exists = repo.existsById(job.getId());
				if (exists)
					continue;
				// classify via OpenAI
				boolean match = classifier.isMatch(job, candidateProfile);
				if (match) {
					// send alert
					alertService.sendJobAlert(job);
					// store as seen
					JobEntity ent = new JobEntity(job.getId(), job.getTitle(), job.getUrl(), job.getDescription());
					repo.save(ent);
				} else {
					// Save non-matches optionally to avoid repeated classification
					JobEntity ent = new JobEntity(job.getId(), job.getTitle(), job.getUrl(), "NOT_MATCH");
					repo.save(ent);
				}
			}
		}
		System.out.println("Agent run finished at " + new Date());
	}
}
