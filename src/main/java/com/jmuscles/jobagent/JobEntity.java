package com.jmuscles.jobagent;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "jobs")
public class JobEntity {
	@Id
	private String id; // use url or generated hash

	private String title;
	private String url;

	@Column(length = 4096)
	private String summary;

	public JobEntity() {
	}

	public JobEntity(String id, String title, String url, String summary) {
		this.id = id;
		this.title = title;
		this.url = url;
		this.summary = summary;
	}

	// getters and setters omitted for brevity — generate them
	// ...
	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getUrl() {
		return url;
	}

	public void setUrl(String url) {
		this.url = url;
	}

	public String getSummary() {
		return summary;
	}

	public void setSummary(String summary) {
		this.summary = summary;
	}
}
