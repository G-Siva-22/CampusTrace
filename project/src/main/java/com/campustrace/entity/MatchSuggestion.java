package com.campustrace.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.campustrace.enums.MatchStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "match_suggestion", uniqueConstraints = {
		@UniqueConstraint(columnNames = { "lost_report_id", "found_report_id" })
})
public class MatchSuggestion {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "lost_report_id", nullable = false)
	private ItemReport lostReport;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "found_report_id", nullable = false)
	private ItemReport foundReport;

	@Column(nullable = false, precision = 5, scale = 2)
	private BigDecimal score;

	@Column(precision = 5, scale = 2)
	private BigDecimal categoryScore;

	@Column(precision = 5, scale = 2)
	private BigDecimal descriptionScore;

	@Column(precision = 5, scale = 2)
	private BigDecimal locationScore;

	@Column(precision = 5, scale = 2)
	private BigDecimal timeScore;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false)
	private MatchStatus status = MatchStatus.PENDING;

	@Column(nullable = false)
	private LocalDateTime createdAt;

	@OneToOne(mappedBy = "match")
	private Handoff handoff;

	@PrePersist
	void prePersist() {
		if (createdAt == null) {
			createdAt = LocalDateTime.now();
		}
		if (status == null) {
			status = MatchStatus.PENDING;
		}
	}

	public Long getId() {
		return id;
	}

	public ItemReport getLostReport() {
		return lostReport;
	}

	public void setLostReport(ItemReport lostReport) {
		this.lostReport = lostReport;
	}

	public ItemReport getFoundReport() {
		return foundReport;
	}

	public void setFoundReport(ItemReport foundReport) {
		this.foundReport = foundReport;
	}

	public BigDecimal getScore() {
		return score;
	}

	public void setScore(BigDecimal score) {
		this.score = score;
	}

	public BigDecimal getCategoryScore() {
		return categoryScore;
	}

	public void setCategoryScore(BigDecimal categoryScore) {
		this.categoryScore = categoryScore;
	}

	public BigDecimal getDescriptionScore() {
		return descriptionScore;
	}

	public void setDescriptionScore(BigDecimal descriptionScore) {
		this.descriptionScore = descriptionScore;
	}

	public BigDecimal getLocationScore() {
		return locationScore;
	}

	public void setLocationScore(BigDecimal locationScore) {
		this.locationScore = locationScore;
	}

	public BigDecimal getTimeScore() {
		return timeScore;
	}

	public void setTimeScore(BigDecimal timeScore) {
		this.timeScore = timeScore;
	}

	public MatchStatus getStatus() {
		return status;
	}

	public void setStatus(MatchStatus status) {
		this.status = status;
	}

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public Handoff getHandoff() {
		return handoff;
	}
}
