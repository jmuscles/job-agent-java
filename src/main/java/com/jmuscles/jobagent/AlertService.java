package com.jmuscles.jobagent;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class AlertService {

	private final JavaMailSender mailSender;
	@Value("${alerts.to}")
	private String alertTo;

	public AlertService(JavaMailSender mailSender) {
		this.mailSender = mailSender;
	}

	public void sendJobAlert(JobFetcher.JobListing job) {
		try {
			SimpleMailMessage msg = new SimpleMailMessage();
			msg.setTo(alertTo);
			msg.setSubject("New Matching Job: " + job.getTitle());
			String body = job.getTitle() + "\n" + job.getUrl() + "\n\nExtract:\n"
					+ (job.getDescription() != null ? job.getDescription() : "");
			msg.setText(body);
			mailSender.send(msg);
			System.out.println("Alert sent for job: " + job.getTitle());
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
