package com.campustrace.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.campustrace.entity.MatchSuggestion;

@Service
public class NotificationService {

	private final JavaMailSender mailSender;
	private final String fromAddress;

	public NotificationService(JavaMailSender mailSender, @Value("${campustrace.mail.from}") String fromAddress) {
		this.mailSender = mailSender;
		this.fromAddress = fromAddress;
	}

	public void notifyNewMatch(MatchSuggestion match) {
		send(match.getLostReport().getUser().getEmail(), "Possible match found for " + match.getLostReport().getTitle(),
				"A possible found-item match was detected for your lost report. Match score: " + match.getScore() + "%.");
		send(match.getFoundReport().getUser().getEmail(), "Your found item may match a lost report",
				"CampusTrace found a possible owner for your found report. Match score: " + match.getScore() + "%.");
	}

	private void send(String to, String subject, String body) {
		try {
			SimpleMailMessage message = new SimpleMailMessage();
			message.setFrom(fromAddress);
			message.setTo(to);
			message.setSubject(subject);
			message.setText(body);
			mailSender.send(message);
		} catch (Exception ex) {
			System.out.println("CampusTrace email notification skipped for " + to + ": " + ex.getMessage());
		}
	}
}
